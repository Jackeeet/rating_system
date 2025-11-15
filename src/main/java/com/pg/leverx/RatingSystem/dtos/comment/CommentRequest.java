package com.pg.leverx.RatingSystem.dtos.comment;

import java.util.UUID;

public record CommentRequest(String message, Integer rating, UUID authorId) {
}
