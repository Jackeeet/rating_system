package com.pg.leverx.RatingSystem.controllers.comment;

import com.pg.leverx.RatingSystem.dtos.comment.CommentRequest;
import com.pg.leverx.RatingSystem.dtos.comment.CommentResponse;
import com.pg.leverx.RatingSystem.dtos.comment.CommentWithSellerRequest;
import com.pg.leverx.RatingSystem.security.AppUserDetails;
import com.pg.leverx.RatingSystem.services.comment.CommentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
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
    public ResponseEntity<List<CommentResponse>> getSellerComments(
            @PathVariable UUID sellerId,
            @RequestParam(required = false) Boolean approved,
            @AuthenticationPrincipal AppUserDetails userDetails
    ) {
        UUID currentUserId = userDetails == null ? null : userDetails.user.getId();
        List<CommentResponse> sellerComments = this.commentService.getCommentsForSeller(
                sellerId, approved, currentUserId
        );
        return ResponseEntity.ok(sellerComments);
    }

    @PostMapping(value = "/{sellerId}/comments")
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable UUID sellerId,
            @Valid @RequestBody CommentRequest comment,
            @AuthenticationPrincipal AppUserDetails userDetails
    ) {
        UUID currentUserId = userDetails == null ? null : userDetails.user.getId();
        CommentResponse createdComment = this.commentService.createCommentForSeller(
                sellerId, comment, currentUserId
        );
        return ResponseEntity
                .created(getNewCommentLocation(sellerId, createdComment.id()))
                .body(createdComment);
    }

    @PostMapping(value = "/new/comments")
    public ResponseEntity<CommentResponse> addCommentForNewSeller(
            @Valid @RequestBody CommentWithSellerRequest commentSellerRequest,
            @AuthenticationPrincipal AppUserDetails userDetails
    ) {
        UUID currentUserId = userDetails == null ? null : userDetails.user.getId();
        CommentResponse comment = this.commentService.createCommentAndSeller(
                commentSellerRequest, currentUserId
        );
        return ResponseEntity
                .created(getNewCommentLocation(comment.seller().id(), comment.id()))
                .body(comment);
    }

    @GetMapping(value = "/{sellerId}/comments/{commentId}")
    public ResponseEntity<CommentResponse> getComment(
            @PathVariable UUID sellerId,
            @PathVariable UUID commentId,
            @AuthenticationPrincipal AppUserDetails userDetails
    ) {
        UUID currentUserId = userDetails == null ? null : userDetails.user.getId();
        CommentResponse comment = this.commentService.getCommentForSeller(
                sellerId, commentId, currentUserId
        );
        return ResponseEntity.ok(comment);
    }

    @PutMapping(value = "/{sellerId}/comments/{commentId}")
    public ResponseEntity<CommentResponse> updateComment(
            @PathVariable UUID sellerId, @PathVariable UUID commentId,
            @Valid @RequestBody CommentRequest edit,
            @AuthenticationPrincipal AppUserDetails userDetails
    ) {
        UUID currentUserId = userDetails == null ? null : userDetails.user.getId();
        CommentResponse updated = this.commentService.updateCommentForSeller(
                sellerId, commentId, edit, currentUserId
        );
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping(value = "/{sellerId}/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable UUID sellerId, @PathVariable UUID commentId,
            @AuthenticationPrincipal AppUserDetails userDetails
    ) {
        UUID currentUserId = userDetails == null ? null : userDetails.user.getId();
        this.commentService.deleteCommentForSeller(sellerId, commentId, currentUserId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping(value = "/{sellerId}/comments/{commentId}/verify")
    public ResponseEntity<CommentResponse> verifyComment(
            @PathVariable UUID sellerId, @PathVariable UUID commentId, @RequestParam Boolean approved
    ) {
        CommentResponse verified = this.commentService.verifyCommentForSeller(
                sellerId, commentId, approved
        );
        return ResponseEntity.ok(verified);
    }

    private URI getNewCommentLocation(UUID sellerId, UUID commentId) {
        return URI.create("/users/" + sellerId + "/comments/" + commentId);
    }
}
