package com.pg.leverx.RatingSystem.dtos.game;

import java.util.UUID;

public record GameObjectRequest(UUID sellerId, String title, String text, GameRequest game) {
}
