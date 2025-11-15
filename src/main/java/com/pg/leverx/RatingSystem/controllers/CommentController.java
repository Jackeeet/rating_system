package com.pg.leverx.RatingSystem.controllers;

import com.pg.leverx.RatingSystem.dtos.comment.CommentRequest;
import com.pg.leverx.RatingSystem.dtos.comment.CommentResponse;
import com.pg.leverx.RatingSystem.services.CommentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class CommentController {
    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping(value = "/{sellerId}/comments/{commentId}")
    public CommentResponse getComment(@PathVariable UUID sellerId, @PathVariable UUID commentId) {
        return this.commentService.getCommentForSeller(sellerId, commentId);
    }

    @GetMapping(value = "/{sellerId}/comments")
    public List<CommentResponse> getSellerComments(
            @PathVariable UUID sellerId, @RequestParam(required = false) Boolean approved
    ) {
        return this.commentService.getCommentsForSeller(sellerId, approved);
    }

    @PostMapping(value = "/{sellerId}/comments")
    public CommentResponse addComment(@PathVariable UUID sellerId, @RequestBody CommentRequest comment) {
        return this.commentService.createCommentForSeller(sellerId, comment);
    }

    @PutMapping(value = "/{sellerId}/comments/{commentId}")
    public CommentResponse updateComment(
            @PathVariable UUID sellerId, @PathVariable UUID commentId, @RequestBody CommentRequest edit
    ) {
        return this.commentService.updateCommentForSeller(sellerId, commentId, edit);
    }

    @DeleteMapping(value = "/{sellerId}/comments/{commentId}")
    public void deleteComment(@PathVariable UUID sellerId, @PathVariable UUID commentId) {
        this.commentService.deleteCommentForSeller(sellerId, commentId);
    }

    @PatchMapping(value = "/{sellerId}/comments/{commentId}/verify")
    public CommentResponse verifyComment(
            @PathVariable UUID sellerId, @PathVariable UUID commentId, @RequestParam Boolean approved
    ) {
        return this.commentService.verifyCommentForSeller(sellerId, commentId, approved);
    }
}
