package com.pg.leverx.RatingSystem.builders;

import com.pg.leverx.RatingSystem.dtos.user.UserRequest;
import com.pg.leverx.RatingSystem.models.user.User;
import com.pg.leverx.RatingSystem.models.user.UserRole;
import com.pg.leverx.RatingSystem.services.user.UserService;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class UserBuilder {
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final RandomStringUtils passwordGenerator = RandomStringUtils.secure();

    public UserBuilder(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    public User fromParams(String firstName, String lastName, String email, UserRole role) {
        return this.userService.createUser(
                firstName, lastName, email,
                passwordEncoder.encode(generateSystemPassword()), role
        );
    }

    public User fromRequest(UserRequest request, UserRole role) {
        return this.userService.createUser(
                request.firstName(), request.lastName(), request.email(),
                passwordEncoder.encode(request.password()), role
        );
    }

    public User updateFromRequest(User existingUser, UserRequest request) {
        existingUser.setFirstName(request.firstName());
        existingUser.setLastName(request.lastName());
        existingUser.setPassword(passwordEncoder.encode(request.password()));
        return this.userService.updateUser(existingUser);
    }

    private String generateSystemPassword() {
        Character digit = passwordGenerator.nextNumeric(1).charAt(0);
        Character upper = passwordGenerator.nextAlphabetic(1).toUpperCase().charAt(0);
        Character lower = passwordGenerator.nextAlphabetic(1).toLowerCase().charAt(0);
        List<Character> chars = new ArrayList<>(List.of(digit, upper, lower));
        for (Character ch : passwordGenerator.nextAlphanumeric(5).toCharArray()) {
            chars.add(ch);
        }
        Collections.shuffle(chars);
        return chars.stream().map(String::valueOf).reduce("", String::concat);
    }
}
