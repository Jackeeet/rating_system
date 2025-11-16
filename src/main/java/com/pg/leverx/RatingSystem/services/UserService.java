package com.pg.leverx.RatingSystem.services;

import com.pg.leverx.RatingSystem.dtos.user.UserResponse;
import com.pg.leverx.RatingSystem.mappers.UserMapper;
import com.pg.leverx.RatingSystem.models.user.User;
import com.pg.leverx.RatingSystem.models.user.UserRole;
import com.pg.leverx.RatingSystem.repositories.user.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    public User tryGetById(UUID id) {
        return this.userRepository.findById(id).orElseThrow(
                () -> new IllegalArgumentException("User with id " + id + " not found")
        );
    }

    public User tryGetSeller(UUID sellerId) {
        Optional<User> seller = this.userRepository.findById(sellerId);
        if (seller.isEmpty()) {
            throw new IllegalArgumentException("User with id " + sellerId + " not found");
        }

        if (seller.get().getRole() != UserRole.SELLER) {
            throw new IllegalArgumentException("User with id " + sellerId + " is not a seller");
        }

        return seller.get();
    }

    public List<UserResponse> getUsers(Boolean approved) {
        if (approved == null) {
            // todo: check that current user is admin before showing unverified users
        }

        return userMapper.toUserResponseList(userRepository.findAllByApproved(approved));
    }

    public List<UserResponse> getApprovedSellers() {
        List<User> approvedSellers = userRepository.findAllByRoleAndApproved(UserRole.SELLER, true);
        return userMapper.toUserResponseList(approvedSellers);
    }

    public UserResponse verifyUser(UUID userId, Boolean approved) {
        if (approved == null) {
            throw new IllegalArgumentException("Expected 'approved' to be true or false");
        }

        User user = this.userRepository.findById(userId).orElseThrow(
                () -> new IllegalArgumentException("User with id " + userId + " does not exist")
        );

        if (user.isApproved() != null) {
            throw new IllegalArgumentException("User " + user.getId() + " is already verified");
        }

        user.setApproved(approved);
        return this.userMapper.toUserResponse(this.userRepository.save(user));
    }
}
