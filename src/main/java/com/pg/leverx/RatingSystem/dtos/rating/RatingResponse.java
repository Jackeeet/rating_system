package com.pg.leverx.RatingSystem.dtos.rating;

import com.pg.leverx.RatingSystem.dtos.user.UserResponse;

public record RatingResponse(UserResponse user, Double rating, Long commentCount) {
}
