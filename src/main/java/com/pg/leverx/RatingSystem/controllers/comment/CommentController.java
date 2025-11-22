package com.pg.leverx.RatingSystem.controllers.comment;

import com.pg.leverx.RatingSystem.dtos.comment.CommentRequest;
import com.pg.leverx.RatingSystem.dtos.comment.CommentResponse;
import com.pg.leverx.RatingSystem.dtos.comment.CommentWithSellerRequest;
import com.pg.leverx.RatingSystem.security.AppUserDetails;
import com.pg.leverx.RatingSystem.services.comment.CommentService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@Validated
@RequestMapping("/users")
public class CommentController {
    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping(value = "/{sellerId}/comments")
    public List<CommentResponse> getSellerComments(
            @PathVariable UUID sellerId,
            @RequestParam(required = false) Boolean approved,
            @AuthenticationPrincipal AppUserDetails userDetails
    ) {
        UUID currentUserId = userDetails == null ? null : userDetails.user.getId();
        return this.commentService.getCommentsForSeller(sellerId, approved, currentUserId);
    }

    @PostMapping(value = "/{sellerId}/comments")
    public CommentResponse addComment(
            @PathVariable UUID sellerId,
            @Valid @RequestBody CommentRequest comment,
            @AuthenticationPrincipal AppUserDetails userDetails
    ) {
        UUID currentUserId = userDetails == null ? null : userDetails.user.getId();
        return this.commentService.createCommentForSeller(sellerId, comment, currentUserId);
    }

    @PostMapping(value = "/new/comments")
    public CommentResponse addCommentForNewSeller(
            @Valid @RequestBody CommentWithSellerRequest commentSellerRequest,
            @AuthenticationPrincipal AppUserDetails userDetails
    ) {
        UUID currentUserId = userDetails == null ? null : userDetails.user.getId();
        return this.commentService.createCommentAndSeller(commentSellerRequest, currentUserId);
    }

    @GetMapping(value = "/{sellerId}/comments/{commentId}")
    public CommentResponse getComment(
            @PathVariable UUID sellerId,
            @PathVariable UUID commentId,
            @AuthenticationPrincipal AppUserDetails userDetails
    ) {
        UUID currentUserId = userDetails == null ? null : userDetails.user.getId();
        return this.commentService.getCommentForSeller(sellerId, commentId, currentUserId);
    }

    @PutMapping(value = "/{sellerId}/comments/{commentId}")
    public CommentResponse updateComment(
            @PathVariable UUID sellerId, @PathVariable UUID commentId,
            @Valid @RequestBody CommentRequest edit,
            @AuthenticationPrincipal AppUserDetails userDetails
    ) {
        UUID currentUserId = userDetails == null ? null : userDetails.user.getId();
        return this.commentService.updateCommentForSeller(sellerId, commentId, edit, currentUserId);
    }

    @DeleteMapping(value = "/{sellerId}/comments/{commentId}")
    public void deleteComment(
            @PathVariable UUID sellerId, @PathVariable UUID commentId,
            @AuthenticationPrincipal AppUserDetails userDetails
    ) {
        UUID currentUserId = userDetails == null ? null : userDetails.user.getId();
        this.commentService.deleteCommentForSeller(sellerId, commentId, currentUserId);
    }

    @PatchMapping(value = "/{sellerId}/comments/{commentId}/verify")
    public CommentResponse verifyComment(
            @PathVariable UUID sellerId, @PathVariable UUID commentId, @RequestParam Boolean approved
    ) {
        return this.commentService.verifyCommentForSeller(sellerId, commentId, approved);
    }
}
