package com.pg.leverx.RatingSystem.mappers.comment;

import com.pg.leverx.RatingSystem.dtos.comment.CommentRequest;
import com.pg.leverx.RatingSystem.dtos.comment.CommentResponse;
import com.pg.leverx.RatingSystem.mappers.user.UserMapper;
import com.pg.leverx.RatingSystem.models.comment.Comment;
import com.pg.leverx.RatingSystem.models.comment.CommentEdit;
import com.pg.leverx.RatingSystem.models.user.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CommentMapper {
    private final UserMapper userMapper;

    public CommentMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public Comment fromCommentRequest(CommentRequest cr, User seller, User author) {
        if (cr == null) {
            return null;
        }

        return new Comment(seller, author, cr.message(), cr.rating());
    }

    public CommentResponse toCommentResponse(Comment comment) {
        if (comment == null) {
            return null;
        }

        return new CommentResponse(
                comment.getId(), this.userMapper.toUserResponse(comment.getSeller()),
                comment.getMessage(), comment.getRating(),
                this.userMapper.toUserResponse(comment.getAuthor()), comment.getApproved()
        );
    }

    public List<CommentResponse> toCommentResponseList(List<Comment> comments) {
        return comments.stream().map(this::toCommentResponse).toList();
    }

    public CommentResponse toEditedCommentResponse(Comment comment, CommentEdit edit) {
        if (comment == null || edit == null) {
            throw new IllegalArgumentException("Expected both comment and edit to be non-null");
        }

        return new CommentResponse(
                comment.getId(), this.userMapper.toUserResponse(comment.getSeller()),
                edit.getMessage(), edit.getRating(),
                this.userMapper.toUserResponse(comment.getAuthor()), null
        );
    }
}
