package com.pg.leverx.RatingSystem.controllers.user;

import com.pg.leverx.RatingSystem.dtos.rating.RatingResponse;
import com.pg.leverx.RatingSystem.dtos.user.UserResponse;
import com.pg.leverx.RatingSystem.services.rating.RatingService;
import com.pg.leverx.RatingSystem.services.user.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;
    private final RatingService ratingService;

    public UserController(UserService userService, RatingService ratingService) {
        this.userService = userService;
        this.ratingService = ratingService;
    }

    @GetMapping(value = "")
    public List<UserResponse> getUsers(@RequestParam(required = false) Boolean approved) {
        return this.userService.getUsers(approved);
    }

    @PatchMapping(value = "/{userId}/verify")
    public UserResponse verifyUser(@PathVariable UUID userId, @RequestParam Boolean approved) {
        return this.userService.verifyUser(userId, approved);
    }

    @GetMapping(value = "/sellers")
    public List<UserResponse> getSellers() {
        return this.userService.getApprovedSellers();
    }

    @GetMapping(value = "/sellers/ratings")
    public List<RatingResponse> getSellersRatings(
            @RequestParam(required = false) Boolean top,
            @RequestParam(required = false) Integer maxSellers,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) Double maxRating,
            @RequestParam(required = false) UUID gameId,
            @RequestParam(required = false) UUID categoryId
    ) {
        return this.ratingService.calculateSellersRatings(
                top, maxSellers, minRating, maxRating, gameId, categoryId
        );
    }

    @GetMapping(value = "/sellers/{sellerId}/rating")
    public RatingResponse getSellerRating(@PathVariable UUID sellerId) {
        return this.ratingService.calculateSellerRating(sellerId);
    }
}
