package com.pg.leverx.RatingSystem.mappers;

import com.pg.leverx.RatingSystem.dtos.comment.CommentRequest;
import com.pg.leverx.RatingSystem.dtos.comment.CommentResponse;
import com.pg.leverx.RatingSystem.models.comment.Comment;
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
}
