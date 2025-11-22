package com.pg.leverx.RatingSystem.controllers.game;

import com.pg.leverx.RatingSystem.dtos.game.GameObjectRequest;
import com.pg.leverx.RatingSystem.dtos.game.GameObjectResponse;
import com.pg.leverx.RatingSystem.security.AppUserDetails;
import com.pg.leverx.RatingSystem.services.game.GameObjectService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@Validated
@RequestMapping("/object")
public class GameObjectController {
    private final GameObjectService gameObjectService;

    public GameObjectController(GameObjectService gameObjectService) {
        this.gameObjectService = gameObjectService;
    }

    @GetMapping(value = "")
    public List<GameObjectResponse> getGameObjects(@RequestParam(required = false) UUID sellerId) {
        return this.gameObjectService.getGameObjects(sellerId);
    }

    @PostMapping(value = "")
    public GameObjectResponse addGameObject(@Valid @RequestBody GameObjectRequest gameObject) {
        return this.gameObjectService.createGameObject(gameObject);
    }

    @GetMapping(value = "/{objectId}")
    public GameObjectResponse getGameObject(@PathVariable UUID objectId) {
        return this.gameObjectService.getGameObject(objectId);
    }

    @PutMapping(value = "/{objectId}")
    public GameObjectResponse editGameObject(
            @PathVariable UUID objectId,
            @Valid @RequestBody GameObjectRequest edit,
            @AuthenticationPrincipal AppUserDetails userDetails
    ) {
        UUID currentUserId = userDetails == null ? null : userDetails.user.getId();
        return this.gameObjectService.updateGameObject(objectId, edit, currentUserId);
    }

    @DeleteMapping(value = "/{objectId}")
    public void deleteGameObject(
            @PathVariable UUID objectId,
            @AuthenticationPrincipal AppUserDetails userDetails
    ) {
        UUID currentUserId = userDetails == null ? null : userDetails.user.getId();
        this.gameObjectService.deleteGameObject(objectId, currentUserId);
    }
}
