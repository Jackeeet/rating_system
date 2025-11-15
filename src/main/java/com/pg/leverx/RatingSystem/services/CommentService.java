package com.pg.leverx.RatingSystem.services;

import com.pg.leverx.RatingSystem.dtos.comment.CommentRequest;
import com.pg.leverx.RatingSystem.dtos.comment.CommentResponse;
import com.pg.leverx.RatingSystem.mappers.CommentMapper;
import com.pg.leverx.RatingSystem.models.comment.Comment;
import com.pg.leverx.RatingSystem.models.comment.CommentEdit;
import com.pg.leverx.RatingSystem.models.user.User;
import com.pg.leverx.RatingSystem.models.user.UserRole;
import com.pg.leverx.RatingSystem.repositories.comment.CommentEditRepository;
import com.pg.leverx.RatingSystem.repositories.comment.CommentRepository;
import com.pg.leverx.RatingSystem.repositories.user.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

@Service
public class CommentService {
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final CommentEditRepository commentEditRepository;
    private final CommentMapper commentMapper;

    public CommentService(
            UserRepository userRepository, CommentRepository commentRepository,
            CommentEditRepository commentEditRepository, CommentMapper commentMapper
    ) {
        this.userRepository = userRepository;
        this.commentRepository = commentRepository;
        this.commentEditRepository = commentEditRepository;
        this.commentMapper = commentMapper;
    }

    // todo figure out if we need to filter by verified
    @Transactional
    public CommentResponse getCommentForSeller(UUID sellerId, UUID commentId) {
        Comment comment = this.commentRepository.findById(commentId)
                .orElseThrow(noCommentFoundException(commentId));
        checkSellerIdMatch(sellerId, comment);
        return this.commentMapper.toCommentResponse(comment);
    }

    @Transactional
    public List<CommentResponse> getCommentsForSeller(UUID sellerId, Boolean approved) {
        if (approved == null) {
            // todo: check that current user is admin before showing unapproved comments
        }

        List<Comment> comments = commentRepository.findAllBySellerIdAndApproved(sellerId, approved);
        return this.commentMapper.toCommentResponseList(comments);
    }

    @Transactional
    public CommentResponse createCommentForSeller(UUID sellerId, CommentRequest commentRequest) {
        User seller = tryGetSeller(sellerId);
        UUID authorId = commentRequest.authorId();
        User author = null;
        if (authorId != null) {
            author = this.userRepository.findById(authorId).orElseThrow(
                    () -> new IllegalArgumentException("User with id " + authorId + " does not exist")
            );

            // each authenticated user can only leave 1 comment per seller. If a comment from this user
            // already exists, we replace its data with the provided info and re-verify it
            Optional<Comment> existingComment = this.commentRepository.findBySellerIdAndAuthorId(sellerId, authorId);
            if (existingComment.isPresent()) {
                // we are replacing the comment. If there was an unverified/declined edit, it is not relevant anymore.
                CommentEdit edit = existingComment.get().getCommentEdit();
                if (edit != null) {
                    this.commentEditRepository.deleteById(edit.getId());
                }

                Comment updatedComment = this.commentMapper.fromCommentRequest(commentRequest, seller, author);
                updatedComment.setId(existingComment.get().getId());
                updatedComment = this.commentRepository.save(updatedComment);
                return this.commentMapper.toCommentResponse(updatedComment);
            }
        }

        Comment comment = this.commentRepository.save(
                this.commentMapper.fromCommentRequest(commentRequest, seller, author)
        );
        return this.commentMapper.toCommentResponse(comment);
    }

    @Transactional
    public CommentResponse verifyCommentForSeller(UUID sellerId, UUID commentId, Boolean approved) {
        if (approved == null) {
            throw new IllegalArgumentException("Expected 'approved' to be true or false");
        }

        Comment comment = this.commentRepository.findById(commentId).orElseThrow(noCommentFoundException(commentId));
        checkSellerIdMatch(sellerId, comment);

        if (comment.getApproved() == null) {
            // the comment is not verified yet, we can just apply the admin's decision
            comment.setApproved(approved);
            comment = commentRepository.save(comment);
            return this.commentMapper.toCommentResponse(comment);
        }

        // the comment has already been verified, but there may be an edit waiting to be verified

        if (!comment.getApproved()) {
            // the comment is declined. Any updates to it will have set approved = null, so there is no linked edit.
            throw new IllegalArgumentException("Comment " + comment.getId() + " is already declined");
        }

        CommentEdit edit = comment.getCommentEdit();
        if (edit == null || edit.getDeclined()) {
            // the comment is approved, and there's no edit, or the edit has been declined - nothing to verify
            throw new IllegalArgumentException("Comment " + comment.getId() + " is already approved");
        }

        // the comment is approved, and the edit has not been verified - we're now verifying the edit
        if (!approved) {
            // edit is declined - comment stays as-is
            edit.setDeclined(true);
            CommentEdit _ = this.commentEditRepository.save(edit);
            return this.commentMapper.toCommentResponse(comment);
        }

        // edit is approved - update the original comment with the edited info, delete the edit record
        comment.setMessage(edit.getMessage());
        comment.setRating(edit.getRating());
        comment.setUpdatedAt(edit.getUpdatedAt());
        comment.setApproved(true);
        comment.setCommentEdit(null);
        Comment updatedComment = this.commentRepository.save(comment);
        this.commentEditRepository.deleteById(edit.getId());
        return this.commentMapper.toCommentResponse(updatedComment);
    }

    @Transactional
    public CommentResponse updateCommentForSeller(UUID sellerId, UUID commentId, CommentRequest edit) {
        Comment original = this.commentRepository.findById(commentId)
                .orElseThrow(noCommentFoundException(commentId));
        checkSellerIdMatch(sellerId, original);

        if (original.getApproved() == null) {
            // the comment hasn't been verified by an admin yet. We can update it right away
            original.setMessage(edit.message());
            original.setRating(edit.rating());
            original.setUpdatedAt(Instant.now());
            return commentMapper.toCommentResponse(this.commentRepository.save(original));
        }

        if (original.getApproved() == false) {
            // the original comment has been declined. It doesn't count when calculating ratings,
            // so we can update the original comment and mark it as unverified again.
            original.setMessage(edit.message());
            original.setRating(edit.rating());
            original.setUpdatedAt(Instant.now());
            original.setApproved(null);
            return commentMapper.toCommentResponse(this.commentRepository.save(original));
        }

        // at this point, the original comment has been approved. If we simply update it,
        // unverified info may be used in rating calculation, so we should keep the original
        // comment as it is for now and create/update a commentEdit record. Once the edit is verified,
        // we'll use its data to update the original comment and delete the edit (if the edit was approved).

        if (original.getCommentEdit() != null) {
            // the comment already has an edit - it is not yet verified or it is declined, we can update it
            CommentEdit existingEdit = original.getCommentEdit();
            existingEdit.setMessage(edit.message());
            existingEdit.setRating(edit.rating());
            existingEdit.setUpdatedAt(Instant.now());
            existingEdit.setDeclined(false);
            CommentEdit newEdit = this.commentEditRepository.save(existingEdit);
            // returning a CommentResponse that corresponds to the state of the comment as if the edit was approved
            return this.commentMapper.toEditedCommentResponse(original, newEdit);
        }

        // the original comment doesn't have an edit - we can safely create it
        CommentEdit newEdit = this.commentEditRepository.save(
                new CommentEdit(original, edit.message(), edit.rating())
        );
        return this.commentMapper.toEditedCommentResponse(original, newEdit);
    }

    public void deleteCommentForSeller(UUID sellerId, UUID commentId) {
        Comment comment = this.commentRepository.findById(commentId)
                .orElseThrow(noCommentFoundException(commentId));
        if (comment.getAuthor() == null) {
            throw new IllegalArgumentException("Cannot delete a comment from an anonymous author");
        }

        checkSellerIdMatch(sellerId, comment);
        // todo: check that current user is the author

        this.commentRepository.deleteById(commentId);
    }

    private User tryGetSeller(UUID sellerId) {
        Optional<User> seller = this.userRepository.findById(sellerId);
        if (seller.isEmpty()) {
            throw new IllegalArgumentException("User with id " + sellerId + " not found");
        }

        if (seller.get().getRole() != UserRole.SELLER) {
            throw new IllegalArgumentException("User with id " + sellerId + " is not a seller");
        }

        return seller.get();
    }

    private static void checkSellerIdMatch(UUID sellerId, Comment comment) {
        if (!sellerId.equals(comment.getSeller().getId())) {
            throw new IllegalArgumentException(
                    "Comment with id " + comment.getId() + " does not belong to seller with id" + sellerId
            );
        }
    }

    private Supplier<IllegalArgumentException> noCommentFoundException(UUID commentId) {
        return () -> new IllegalArgumentException("Comment with id " + commentId + " not found");
    }
}
