package com.pg.leverx.RatingSystem.controllers.game;

import com.pg.leverx.RatingSystem.dtos.game.GameObjectRequest;
import com.pg.leverx.RatingSystem.dtos.game.GameObjectResponse;
import com.pg.leverx.RatingSystem.security.AppUserDetails;
import com.pg.leverx.RatingSystem.services.game.GameObjectService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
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
    public ResponseEntity<List<GameObjectResponse>> getGameObjects(@RequestParam(required = false) UUID sellerId) {
        return ResponseEntity.ok(this.gameObjectService.getGameObjects(sellerId));
    }

    @PostMapping(value = "")
    public ResponseEntity<GameObjectResponse> addGameObject(
            @Valid @RequestBody GameObjectRequest gameObject,
            @AuthenticationPrincipal AppUserDetails userDetails
    ) {
        UUID currentUserId = userDetails == null ? null : userDetails.user.getId();
        GameObjectResponse createdObject = this.gameObjectService.createGameObject(gameObject, currentUserId);
        URI location = URI.create("/object/" + createdObject.id());
        return ResponseEntity.created(location).body(createdObject);
    }

    @GetMapping(value = "/{objectId}")
    public ResponseEntity<GameObjectResponse> getGameObject(@PathVariable UUID objectId) {
        return ResponseEntity.ok(this.gameObjectService.getGameObject(objectId));
    }

    @PutMapping(value = "/{objectId}")
    public ResponseEntity<GameObjectResponse> editGameObject(
            @PathVariable UUID objectId,
            @Valid @RequestBody GameObjectRequest edit,
            @AuthenticationPrincipal AppUserDetails userDetails
    ) {
        UUID currentUserId = userDetails == null ? null : userDetails.user.getId();
        return ResponseEntity.ok(this.gameObjectService.updateGameObject(objectId, edit, currentUserId));
    }

    @DeleteMapping(value = "/{objectId}")
    public ResponseEntity<Void> deleteGameObject(
            @PathVariable UUID objectId,
            @AuthenticationPrincipal AppUserDetails userDetails
    ) {
        UUID currentUserId = userDetails == null ? null : userDetails.user.getId();
        this.gameObjectService.deleteGameObject(objectId, currentUserId);
        return ResponseEntity.noContent().build();
    }
}
