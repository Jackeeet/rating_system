package com.pg.leverx.RatingSystem.dtos.comment;

import com.pg.leverx.RatingSystem.dtos.user.UserResponse;

import java.util.UUID;

public record CommentResponse(UUID id, UserResponse seller, String message, Integer rating, UserResponse author,
                              Boolean approved) {
}
