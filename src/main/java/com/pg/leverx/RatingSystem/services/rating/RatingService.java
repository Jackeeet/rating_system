package com.pg.leverx.RatingSystem.services.rating;

import com.pg.leverx.RatingSystem.dtos.rating.RatingResponse;
import com.pg.leverx.RatingSystem.exceptions.SellerNotApprovedException;
import com.pg.leverx.RatingSystem.mappers.user.UserMapper;
import com.pg.leverx.RatingSystem.models.comment.Comment;
import com.pg.leverx.RatingSystem.models.game.Game;
import com.pg.leverx.RatingSystem.models.game.GameCategory;
import com.pg.leverx.RatingSystem.models.game.GameObject;
import com.pg.leverx.RatingSystem.models.user.User;
import com.pg.leverx.RatingSystem.models.user.UserRole;
import com.pg.leverx.RatingSystem.repositories.user.UserRepository;
import com.pg.leverx.RatingSystem.services.user.UserService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class RatingService {
    private final UserService userService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final EntityManager entityManager;

    public RatingService(
            UserService userService, UserRepository userRepository,
            UserMapper userMapper, EntityManager entityManager
    ) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.entityManager = entityManager;
    }

    public RatingResponse calculateSellerRating(UUID sellerId) {
        User maybeSeller = this.userService.tryGetById(sellerId);
        this.userService.checkSeller(maybeSeller);
        if (!Boolean.TRUE.equals(maybeSeller.isApproved())) {
            throw new SellerNotApprovedException(sellerId);
        }

        var rating = this.userRepository.getSellerRating(sellerId);
        return new RatingResponse(
                this.userMapper.toUserResponse(rating.get("seller", User.class)),
                rating.get("rating", Double.class),
                rating.get("commentCount", Long.class)
        );
    }

    public List<RatingResponse> calculateSellersRatings(
            Boolean top, Integer maxSellers,
            Double minRating, Double maxRating,
            UUID gameId, UUID gameCategoryId
    ) {
        if (gameId != null && gameCategoryId != null) {
            throw new IllegalArgumentException("Can only filter either by game id or by category id");
        }

        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> criteriaQuery = builder.createTupleQuery();
        Root<User> seller = criteriaQuery.from(User.class);

        List<Predicate> wherePredicates = new ArrayList<>();
        wherePredicates.add(builder.equal(seller.get("role"), UserRole.SELLER));
        wherePredicates.add(builder.isTrue(seller.get("approved")));

        Join<User, Comment> comment = seller.join("receivedComments", JoinType.LEFT);
        comment.on(builder.isTrue(comment.get("approved")));

        if (gameId != null || gameCategoryId != null) {
            Join<User, GameObject> gameObject = seller.join("gameObjects", JoinType.LEFT);
            Join<GameObject, Game> game = gameObject.join("game", JoinType.INNER);
            if (gameId != null) {
                wherePredicates.add(builder.equal(game.get("id"), gameId));
            } else {
                Join<Game, GameCategory> gameCategory = game.join("categories", JoinType.INNER);
                wherePredicates.add(builder.equal(gameCategory.get("id"), gameCategoryId));
            }
        }

        Expression<Double> avgRating = builder.coalesce(builder.avg(comment.<Double>get("rating")), 0.0);
        Expression<Long> commentCount = builder.countDistinct(comment.get("id"));

        criteriaQuery.multiselect(
                seller.alias("seller"), avgRating.alias("rating"), commentCount.alias("commentCount")
        );

        criteriaQuery.where(builder.and(wherePredicates.toArray(Predicate[]::new)));
        criteriaQuery.groupBy(seller);

        List<Predicate> havingPredicates = new ArrayList<>();
        if (minRating != null && maxRating != null && maxRating < minRating) {
            throw new IllegalArgumentException("Max rating can not be less than min rating");
        }
        if (minRating != null) {
            havingPredicates.add(builder.ge(avgRating, minRating));
        }
        if (maxRating != null) {
            havingPredicates.add(builder.le(avgRating, maxRating));
        }
        if (!havingPredicates.isEmpty()) {
            criteriaQuery.having(builder.and(havingPredicates.toArray(Predicate[]::new)));
        }

        if (Boolean.TRUE.equals(top)) {
            criteriaQuery.orderBy(builder.desc(avgRating), builder.desc(commentCount));
        }

        var query = entityManager.createQuery(criteriaQuery);
        if (maxSellers != null) {
            if (maxSellers <= 0) {
                throw new IllegalArgumentException("Max seller count can not be less than 1");
            }
            query.setMaxResults(maxSellers);
        }

        List<Tuple> resultList = query.getResultList();
        return resultList.stream().map(t ->
                new RatingResponse(
                        this.userMapper.toUserResponse(t.get("seller", User.class)),
                        t.get("rating", Double.class),
                        t.get("commentCount", Long.class)
                )
        ).toList();
    }
}
