package com.pg.leverx.RatingSystem.controllers.game;

import com.pg.leverx.RatingSystem.dtos.game.GameObjectRequest;
import com.pg.leverx.RatingSystem.dtos.game.GameObjectResponse;
import com.pg.leverx.RatingSystem.services.game.GameObjectService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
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
    public GameObjectResponse addGameObject(@RequestBody GameObjectRequest gameObject) {
        return this.gameObjectService.createGameObject(gameObject);
    }

    @GetMapping(value = "/{objectId}")
    public GameObjectResponse getGameObject(@PathVariable UUID objectId) {
        return this.gameObjectService.getGameObject(objectId);
    }

    @PutMapping(value = "/{objectId}")
    public GameObjectResponse editGameObject(
            @PathVariable UUID objectId, @RequestBody GameObjectRequest edit
    ) {
        return this.gameObjectService.updateGameObject(objectId, edit);
    }

    @DeleteMapping(value = "/{objectId}")
    public void deleteGameObject(@PathVariable UUID objectId) {
        this.gameObjectService.deleteGameObject(objectId);
    }
}
