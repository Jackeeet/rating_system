package com.pg.leverx.RatingSystem.services;

import com.pg.leverx.RatingSystem.dtos.comment.CommentRequest;
import com.pg.leverx.RatingSystem.dtos.comment.CommentResponse;
import com.pg.leverx.RatingSystem.mappers.CommentMapper;
import com.pg.leverx.RatingSystem.models.comment.Comment;
import com.pg.leverx.RatingSystem.models.user.User;
import com.pg.leverx.RatingSystem.models.user.UserRole;
import com.pg.leverx.RatingSystem.repositories.comment.CommentRepository;
import com.pg.leverx.RatingSystem.repositories.user.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

@Service
public class CommentService {
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final CommentMapper commentMapper;

    public CommentService(UserRepository userRepository, CommentRepository commentRepository, CommentMapper commentMapper) {
        this.userRepository = userRepository;
        this.commentRepository = commentRepository;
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

    public CommentResponse createCommentForSeller(UUID sellerId, CommentRequest commentRequest) {
        User seller = tryGetSeller(sellerId);
        UUID authorId = commentRequest.authorId();
        User author = null;
        if (authorId != null) {
            // each authenticated user can only leave 1 comment per seller
            if (commentRepository.existsBySellerIdAndAuthorId(seller.getId(), authorId)) {
                throw new IllegalArgumentException(
                        "A comment for seller " + seller.getId() + " by user " + authorId + "already exists."
                );
            }

            author = this.userRepository.findById(authorId).orElseThrow(
                    () -> new IllegalArgumentException("User with id " + authorId + " does not exist")
            );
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

        if (comment.getApproved() != null) {
            throw new IllegalArgumentException("Comment " + comment.getId() + " is already verified");
        }

        comment.setApproved(approved);
        comment = commentRepository.save(comment);
        return this.commentMapper.toCommentResponse(comment);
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
