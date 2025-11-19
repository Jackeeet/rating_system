package com.pg.leverx.RatingSystem.dtos.game;

import com.pg.leverx.RatingSystem.dtos.user.UserResponse;

import java.util.UUID;

public record GameObjectResponse(UUID id, UserResponse seller, String title, String text,
                                 GameResponse game) {
}
