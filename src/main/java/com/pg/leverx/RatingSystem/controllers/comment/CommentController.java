package com.pg.leverx.RatingSystem.controllers.comment;

import com.pg.leverx.RatingSystem.dtos.comment.CommentRequest;
import com.pg.leverx.RatingSystem.dtos.comment.CommentResponse;
import com.pg.leverx.RatingSystem.services.comment.CommentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users/{sellerId}/comments")
public class CommentController {
    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping(value = "")
    public List<CommentResponse> getSellerComments(
            @PathVariable UUID sellerId, @RequestParam(required = false) Boolean approved
    ) {
        return this.commentService.getCommentsForSeller(sellerId, approved);
    }

    @PostMapping(value = "")
    public CommentResponse addComment(@PathVariable UUID sellerId, @RequestBody CommentRequest comment) {
        return this.commentService.createCommentForSeller(sellerId, comment);
    }

    @GetMapping(value = "/{commentId}")
    public CommentResponse getComment(@PathVariable UUID sellerId, @PathVariable UUID commentId) {
        return this.commentService.getCommentForSeller(sellerId, commentId);
    }

    @PutMapping(value = "/{commentId}")
    public CommentResponse updateComment(
            @PathVariable UUID sellerId, @PathVariable UUID commentId, @RequestBody CommentRequest edit
    ) {
        return this.commentService.updateCommentForSeller(sellerId, commentId, edit);
    }

    @DeleteMapping(value = "/{commentId}")
    public void deleteComment(@PathVariable UUID sellerId, @PathVariable UUID commentId) {
        this.commentService.deleteCommentForSeller(sellerId, commentId);
    }

    @PatchMapping(value = "/{commentId}/verify")
    public CommentResponse verifyComment(
            @PathVariable UUID sellerId, @PathVariable UUID commentId, @RequestParam Boolean approved
    ) {
        return this.commentService.verifyCommentForSeller(sellerId, commentId, approved);
    }
}
