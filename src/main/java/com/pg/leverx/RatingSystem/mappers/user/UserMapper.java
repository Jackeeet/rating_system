package com.pg.leverx.RatingSystem.mappers.user;

import com.pg.leverx.RatingSystem.dtos.user.UserResponse;
import com.pg.leverx.RatingSystem.models.user.User;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserMapper {
    public UserResponse toUserResponse(User user) {
        if (user == null) {
            return null;
        }

        return new UserResponse(
                user.getId(), user.getFirstName(),
                user.getLastName(), user.getEmail(),
                user.getRole(), user.getEnabled(), user.isApproved()
        );
    }

    public List<UserResponse> toUserResponseList(List<User> users) {
        return users.stream().map(this::toUserResponse).toList();
    }
}
