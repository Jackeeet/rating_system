package com.pg.leverx.RatingSystem.repositories.game;

import com.pg.leverx.RatingSystem.models.game.GameObject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface GameObjectRepository extends JpaRepository<GameObject, UUID> {
    List<GameObject> findBySellerId(UUID sellerId);
}
