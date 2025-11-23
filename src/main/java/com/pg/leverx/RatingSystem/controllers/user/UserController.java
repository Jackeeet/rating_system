package com.pg.leverx.RatingSystem.controllers.user;

import com.pg.leverx.RatingSystem.dtos.rating.RatingResponse;
import com.pg.leverx.RatingSystem.dtos.user.UserResponse;
import com.pg.leverx.RatingSystem.mappers.user.UserMapper;
import com.pg.leverx.RatingSystem.models.user.User;
import com.pg.leverx.RatingSystem.security.AppUserDetails;
import com.pg.leverx.RatingSystem.services.rating.RatingService;
import com.pg.leverx.RatingSystem.services.user.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@Validated
@RequestMapping("/users")
public class UserController {
    private final UserService userService;
    private final UserMapper userMapper;
    private final RatingService ratingService;

    public UserController(UserService userService, UserMapper userMapper, RatingService ratingService) {
        this.userService = userService;
        this.userMapper = userMapper;
        this.ratingService = ratingService;
    }

    @GetMapping(value = "")
    public ResponseEntity<List<UserResponse>> getUsers(@RequestParam(required = false) Boolean approved) {
        List<User> users = this.userService.getEnabledUsers(approved);
        return ResponseEntity.ok(this.userMapper.toUserResponseList(users));
    }

    @PatchMapping(value = "/{userId}/verify")
    public ResponseEntity<UserResponse> verifyUser(@PathVariable UUID userId, @RequestParam Boolean approved) {
        User verified = this.userService.verifyUser(userId, approved);
        return ResponseEntity.ok(this.userMapper.toUserResponse(verified));
    }

    @GetMapping(value = "/sellers")
    public ResponseEntity<List<UserResponse>> getSellers() {
        List<User> sellers = this.userService.getApprovedSellers();
        return ResponseEntity.ok(this.userMapper.toUserResponseList(sellers));
    }

    // checked
    @GetMapping(value = "/{userId}")
    public ResponseEntity<UserResponse> getUser(
            @PathVariable UUID userId,
            @AuthenticationPrincipal AppUserDetails userDetails
    ) {
        UUID currentUserId = userDetails == null ? null : userDetails.user.getId();
        User user = this.userService.getEnabledUser(userId, currentUserId);
        return ResponseEntity.ok(this.userMapper.toUserResponse(user));
    }

    @GetMapping(value = "/sellers/ratings")
    public ResponseEntity<List<RatingResponse>> getSellersRatings(
            @RequestParam(required = false) Boolean top,
            @RequestParam(required = false) Integer maxSellers,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) Double maxRating,
            @RequestParam(required = false) UUID gameId,
            @RequestParam(required = false) UUID categoryId
    ) {
        List<RatingResponse> ratings = this.ratingService.calculateSellersRatings(
                top, maxSellers, minRating, maxRating, gameId, categoryId
        );
        return ResponseEntity.ok(ratings);
    }

    @GetMapping(value = "/sellers/{sellerId}/rating")
    public ResponseEntity<RatingResponse> getSellerRating(@PathVariable UUID sellerId) {
        return ResponseEntity.ok(this.ratingService.calculateSellerRating(sellerId));
    }
}
