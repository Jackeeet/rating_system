package com.pg.leverx.RatingSystem.services.comment;

import com.pg.leverx.RatingSystem.dtos.comment.CommentRequest;
import com.pg.leverx.RatingSystem.dtos.comment.CommentResponse;
import com.pg.leverx.RatingSystem.dtos.comment.CommentWithSellerRequest;
import com.pg.leverx.RatingSystem.exceptions.NotFoundException;
import com.pg.leverx.RatingSystem.exceptions.SellerNotApprovedException;
import com.pg.leverx.RatingSystem.exceptions.WrongOwnerException;
import com.pg.leverx.RatingSystem.exceptions.WrongRoleException;
import com.pg.leverx.RatingSystem.mappers.comment.CommentMapper;
import com.pg.leverx.RatingSystem.models.comment.Comment;
import com.pg.leverx.RatingSystem.models.comment.CommentEdit;
import com.pg.leverx.RatingSystem.models.user.User;
import com.pg.leverx.RatingSystem.models.user.UserRole;
import com.pg.leverx.RatingSystem.repositories.comment.CommentRepository;
import com.pg.leverx.RatingSystem.builders.UserBuilder;
import com.pg.leverx.RatingSystem.services.user.UserService;
import jakarta.transaction.Transactional;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

@Service
public class CommentService {
    private final UserService userService;
    private final UserBuilder userBuilder;
    private final CommentEditService editService;
    private final CommentRepository commentRepository;
    private final CommentMapper commentMapper;

    public CommentService(
            UserService userService, UserBuilder userBuilder,
            CommentEditService editService,
            CommentRepository commentRepository, CommentMapper commentMapper
    ) {
        this.userService = userService;
        this.userBuilder = userBuilder;
        this.editService = editService;
        this.commentRepository = commentRepository;
        this.commentMapper = commentMapper;
    }

    @Transactional
    public CommentResponse getCommentForSeller(
            UUID sellerId, UUID commentId, UUID currentUserId
    ) {
        Comment comment = this.commentRepository.findById(commentId)
                .orElseThrow(noCommentFoundException(commentId));
        checkSellerIdMatch(sellerId, comment);
        if (!Boolean.TRUE.equals(comment.getApproved())) {
            if (currentUserId == null) {
                throw new InsufficientAuthenticationException("Must be authenticated to get this resource.");
            }
            User currentUser = this.userService.tryGetById(currentUserId);
            boolean accessAllowed = currentUser.getRole() == UserRole.ADMIN ||
                    currentUserId.equals(comment.getAuthor().getId()) ||
                    currentUserId.equals(sellerId);

            if (!accessAllowed) {
                throw currentUser.getRole() == UserRole.ADMIN ?
                        new WrongRoleException(UserRole.ADMIN) :
                        new WrongOwnerException("Comment", comment.getId(), currentUserId);
            }
        }
        return this.commentMapper.toCommentResponse(comment);
    }

    @Transactional
    public List<CommentResponse> getCommentsForSeller(
            UUID sellerId, Boolean approved, UUID currentUserId
    ) {
        if (!Boolean.TRUE.equals(approved)) {
            if (currentUserId == null) {
                throw new InsufficientAuthenticationException("Must be authenticated to get this resource.");
            }
            if (this.userService.tryGetById(currentUserId).getRole() != UserRole.ADMIN) {
                throw new WrongRoleException(UserRole.ADMIN);
            }
        }
        List<Comment> comments = commentRepository.findAllBySellerIdAndApproved(sellerId, approved);
        return this.commentMapper.toCommentResponseList(comments);
    }

    @Transactional
    public CommentResponse createCommentForSeller(
            UUID sellerId, CommentRequest commentRequest, UUID currentUserId
    ) {
        User seller = this.userService.tryGetSeller(sellerId);
        if (!Boolean.TRUE.equals(seller.isApproved())) {
            throw new SellerNotApprovedException(sellerId);
        }
        User author = null;
        if (currentUserId != null) {
            author = this.userService.tryGetById(currentUserId);
            // each authenticated user can only leave 1 comment per seller. If a comment from this user
            // already exists, we replace its data with the provided info and re-verify it
            Optional<Comment> existingComment = this.commentRepository.findBySellerIdAndAuthorId(sellerId, currentUserId);
            if (existingComment.isPresent()) {
                // we are replacing the comment. If there was an unverified/declined edit, it is not relevant anymore.
                this.editService.deleteIfExists(existingComment.get().getCommentEdit());
                Comment updatedComment = this.commentMapper.fromCommentRequest(commentRequest, seller, author);
                updatedComment.setId(existingComment.get().getId());
                return this.commentMapper.toCommentResponse(this.commentRepository.save(updatedComment));
            }
        }

        Comment comment = this.commentRepository.save(
                this.commentMapper.fromCommentRequest(commentRequest, seller, author)
        );
        return this.commentMapper.toCommentResponse(comment);
    }

    @Transactional
    public CommentResponse createCommentAndSeller(
            CommentWithSellerRequest commentSellerRequest, UUID currentUserId
    ) {
        User seller = this.userBuilder.fromParams(
                commentSellerRequest.firstName(), commentSellerRequest.lastName(),
                commentSellerRequest.email(), UserRole.SELLER
        );

        CommentRequest commentInfo = commentSellerRequest.comment();
        User author = null;
        if (currentUserId != null) {
            author = this.userService.tryGetById(currentUserId);
        }
        Comment comment = this.commentMapper.fromCommentRequest(commentInfo, seller, author);
        return this.commentMapper.toCommentResponse(this.commentRepository.save(comment));
    }

    @Transactional
    public CommentResponse verifyCommentForSeller(UUID sellerId, UUID commentId, Boolean approved) {
        if (approved == null) {
            throw new IllegalArgumentException("Expected 'approved' to be true or false");
        }

        Comment comment = this.commentRepository.findById(commentId).orElseThrow(noCommentFoundException(commentId));
        checkSellerIdMatch(sellerId, comment);
        if (!Boolean.TRUE.equals(comment.getSeller().isApproved())) {
            throw new SellerNotApprovedException(comment.getSeller().getId());
        }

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
            this.editService.declineEdit(edit);
            // edit is declined - comment stays as-is
            return this.commentMapper.toCommentResponse(comment);
        }

        // edit is approved - update the original comment with the edited info, delete the edit record
        comment.setMessage(edit.getMessage());
        comment.setRating(edit.getRating());
        comment.setUpdatedAt(edit.getUpdatedAt());
        comment.setApproved(true);
        comment.setCommentEdit(null);
        Comment updatedComment = this.commentRepository.save(comment);
        this.editService.deleteIfExists(edit);
        return this.commentMapper.toCommentResponse(updatedComment);
    }

    @Transactional
    public CommentResponse updateCommentForSeller(
            UUID sellerId, UUID commentId, CommentRequest edit, UUID currentUserId
    ) {
        Comment original = this.commentRepository.findById(commentId)
                .orElseThrow(noCommentFoundException(commentId));
        checkSellerIdMatch(sellerId, original);
        if (original.getAuthor() == null || !original.getAuthor().getId().equals(currentUserId)) {
            throw new WrongOwnerException("Comment", commentId, currentUserId);
        }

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
            CommentEdit newEdit = this.editService.updateEdit(original.getCommentEdit(), edit);
            // returning a CommentResponse that corresponds to the state of the comment as if the edit was approved
            return this.commentMapper.toEditedCommentResponse(original, newEdit);
        }

        // the original comment doesn't have an edit - we can safely create it
        CommentEdit newEdit = this.editService.createEdit(original, edit);
        return this.commentMapper.toEditedCommentResponse(original, newEdit);
    }

    public void deleteCommentForSeller(UUID sellerId, UUID commentId, UUID currentUserId) {
        Comment comment = this.commentRepository.findById(commentId)
                .orElseThrow(noCommentFoundException(commentId));
        if (comment.getAuthor() == null || !comment.getAuthor().getId().equals(currentUserId)) {
            throw new WrongOwnerException("Comment", commentId, currentUserId);
        }

        checkSellerIdMatch(sellerId, comment);

        this.commentRepository.deleteById(commentId);
    }

    private static void checkSellerIdMatch(UUID sellerId, Comment comment) {
        if (!sellerId.equals(comment.getSeller().getId())) {
            throw new IllegalArgumentException(
                    "Comment with id " + comment.getId() + " does not belong to seller with id" + sellerId
            );
        }
    }

    private Supplier<NotFoundException> noCommentFoundException(UUID commentId) {
        return () -> new NotFoundException("Comment", commentId);
    }
}
