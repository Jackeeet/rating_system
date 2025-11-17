package com.pg.leverx.RatingSystem.services;

import com.pg.leverx.RatingSystem.dtos.rating.RatingResponse;
import com.pg.leverx.RatingSystem.mappers.UserMapper;
import com.pg.leverx.RatingSystem.models.user.User;
import com.pg.leverx.RatingSystem.repositories.user.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class RatingService {
    private final UserService userService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public RatingService(UserService userService, UserRepository userRepository, UserMapper userMapper) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    public RatingResponse calculateSellerRating(UUID sellerId) {
        User maybeSeller = this.userService.tryGetById(sellerId);
        this.userService.checkSeller(maybeSeller);

        var rating = this.userRepository.getSellerRating(sellerId);
        return new RatingResponse(
                this.userMapper.toUserResponse(rating.get("seller", User.class)),
                rating.get("rating", Double.class),
                rating.get("commentCount", Long.class)
        );
    }

    public List<RatingResponse> calculateSellersRatings() {
        return this.userRepository.getSellersRatings().stream().map(t ->
                new RatingResponse(
                        this.userMapper.toUserResponse(t.get("seller", User.class)),
                        t.get("rating", Double.class),
                        t.get("commentCount", Long.class)
                )
        ).toList();
    }
}
