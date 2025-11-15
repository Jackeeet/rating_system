package com.pg.leverx.RatingSystem.controllers;

import com.pg.leverx.RatingSystem.dtos.user.UserResponse;
import com.pg.leverx.RatingSystem.services.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping(value = "/")
    public List<UserResponse> getUsers(@RequestParam(required = false) Boolean approved) {
        return this.userService.getUsers(approved);
    }

    @GetMapping(value = "/sellers")
    public List<UserResponse> getSellers() {
        return this.userService.getApprovedSellers();
    }

    @PatchMapping(value = "/{userId}/verify")
    public UserResponse verifyUser(@PathVariable UUID userId, @RequestParam Boolean approved) {
        return this.userService.verifyUser(userId, approved);
    }
}
