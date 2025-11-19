package com.pg.leverx.RatingSystem.mappers.game;

import com.pg.leverx.RatingSystem.dtos.game.GameObjectResponse;
import com.pg.leverx.RatingSystem.mappers.user.UserMapper;
import com.pg.leverx.RatingSystem.models.game.GameObject;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GameObjectMapper {
    private final UserMapper userMapper;
    private final GameMapper gameMapper;

    public GameObjectMapper(UserMapper userMapper, GameMapper gameMapper) {
        this.userMapper = userMapper;
        this.gameMapper = gameMapper;
    }

    public GameObjectResponse toGameObjectResponse(GameObject gameObject) {
        if (gameObject == null) {
            return null;
        }

        return new GameObjectResponse(
                gameObject.getId(), this.userMapper.toUserResponse(gameObject.getSeller()),
                gameObject.getTitle(), gameObject.getText(),
                this.gameMapper.toGameResponse(gameObject.getGame())
        );
    }

    public List<GameObjectResponse> toGameObjectResponseList(List<GameObject> gameObjects) {
        return gameObjects.stream().map(this::toGameObjectResponse).toList();
    }
}
