package com.pg.leverx.RatingSystem.services.game;

import com.pg.leverx.RatingSystem.dtos.game.GameObjectRequest;
import com.pg.leverx.RatingSystem.dtos.game.GameObjectResponse;
import com.pg.leverx.RatingSystem.exceptions.NotFoundException;
import com.pg.leverx.RatingSystem.exceptions.SellerNotApprovedException;
import com.pg.leverx.RatingSystem.exceptions.WrongOwnerException;
import com.pg.leverx.RatingSystem.mappers.game.GameObjectMapper;
import com.pg.leverx.RatingSystem.models.game.Game;
import com.pg.leverx.RatingSystem.models.game.GameObject;
import com.pg.leverx.RatingSystem.models.user.User;
import com.pg.leverx.RatingSystem.repositories.game.GameObjectRepository;
import com.pg.leverx.RatingSystem.services.user.UserService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

@Service
public class GameObjectService {
    private final GameObjectRepository gameObjectRepository;
    private final GameObjectMapper gameObjectMapper;
    private final UserService userService;
    private final GameService gameService;

    public GameObjectService(
            GameObjectRepository gameObjectRepository,
            GameObjectMapper gameObjectMapper,
            UserService userService,
            GameService gameService
    ) {
        this.gameObjectRepository = gameObjectRepository;
        this.gameObjectMapper = gameObjectMapper;
        this.userService = userService;
        this.gameService = gameService;
    }

    @Transactional
    public GameObjectResponse getGameObject(UUID objectId) {
        GameObject gameObject = this.gameObjectRepository.findById(objectId)
                .orElseThrow(noGameObjectFoundException(objectId));
        return this.gameObjectMapper.toGameObjectResponse(gameObject);
    }

    @Transactional
    public List<GameObjectResponse> getGameObjects(UUID sellerId) {
        if (sellerId != null) {
            User seller = this.userService.tryGetSeller(sellerId);
            if (!Boolean.TRUE.equals(seller.isApproved())) {
                throw new SellerNotApprovedException(sellerId);
            }
            List<GameObject> gameObjects = this.gameObjectRepository.findBySellerId(seller.getId());
            return this.gameObjectMapper.toGameObjectResponseList(gameObjects);
        }

        List<GameObject> gameObjects = this.gameObjectRepository.findAll();
        return this.gameObjectMapper.toGameObjectResponseList(gameObjects);
    }

    @Transactional
    public GameObjectResponse createGameObject(GameObjectRequest gameObjectData, UUID currentUserId) {
        if (!gameObjectData.sellerId().equals(currentUserId)) {
            throw new IllegalArgumentException("Cannot create objects for other sellers");
        }
        User seller = this.userService.tryGetSeller(gameObjectData.sellerId());
        if (!Boolean.TRUE.equals(seller.isApproved())) {
            throw new SellerNotApprovedException(seller.getId());
        }
        Game game = this.gameService.getOrCreate(gameObjectData.game());

        GameObject gameObject = this.gameObjectRepository.save(new GameObject(
                gameObjectData.title(), gameObjectData.text(), seller, game
        ));
        return this.gameObjectMapper.toGameObjectResponse(gameObject);
    }

    @Transactional
    public GameObjectResponse updateGameObject(UUID objectId, GameObjectRequest edit, UUID currentUserId) {
        GameObject original = this.gameObjectRepository.findById(objectId)
                .orElseThrow(noGameObjectFoundException(objectId));
        if (!original.getSeller().getId().equals(currentUserId)) {
            throw new WrongOwnerException("GameObject", objectId, currentUserId);
        }

        original.setTitle(edit.title());
        original.setText(edit.text());
        original.setGame(this.gameService.getOrCreate(edit.game()));
        original.setUpdatedAt(Instant.now());

        GameObject saved = this.gameObjectRepository.save(original);
        return this.gameObjectMapper.toGameObjectResponse(saved);
    }

    public void deleteGameObject(UUID objectId, UUID currentUserId) {
        GameObject object = this.gameObjectRepository.findById(objectId)
                .orElseThrow(noGameObjectFoundException(objectId));
        if (!object.getSeller().getId().equals(currentUserId)) {
            throw new WrongOwnerException("GameObject", objectId, currentUserId);
        }

        this.gameObjectRepository.deleteById(object.getId());
    }

    private Supplier<NotFoundException> noGameObjectFoundException(UUID objectId) {
        return () -> new NotFoundException("GameObject", objectId);
    }
}
