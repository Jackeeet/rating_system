package com.pg.leverx.RatingSystem.services.user;

import com.pg.leverx.RatingSystem.exceptions.AlreadyExistsException;
import com.pg.leverx.RatingSystem.exceptions.NotFoundException;
import com.pg.leverx.RatingSystem.exceptions.WrongRoleException;
import com.pg.leverx.RatingSystem.exceptions.auth.UserNotConfirmedException;
import com.pg.leverx.RatingSystem.models.user.User;
import com.pg.leverx.RatingSystem.models.user.UserRole;
import com.pg.leverx.RatingSystem.repositories.user.UserRepository;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User tryGetById(UUID id) {
        return this.userRepository.findById(id).orElseThrow(() -> new NotFoundException("User", id));
    }

    public boolean existsByEmail(String email) {
        return this.userRepository.existsByEmail(email);
    }

    public User tryGetByEmail(String email) {
        return this.userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User", "email", email));
    }

    public void checkSeller(User maybeSeller) {
        if (maybeSeller.getRole() != UserRole.SELLER) {
            throw new IllegalArgumentException("User with id " + maybeSeller.getId() + " is not a seller");
        }
    }

    public User tryGetSeller(UUID sellerId) {
        User maybeSeller = this.tryGetById(sellerId);
        checkSeller(maybeSeller);
        return maybeSeller;
    }

    public User getEnabledUser(UUID userId, UUID currentUserId) {
        User user = tryGetById(userId);
        if (!user.getEnabled()) {
            throw new UserNotConfirmedException(userId);
        }

        if (!Boolean.TRUE.equals(user.isApproved())) {
            if (currentUserId == null) {
                throw new InsufficientAuthenticationException("Must be authenticated to get this resource.");
            }
            User currentUser = tryGetById(currentUserId);
            if (!user.getId().equals(currentUserId) && currentUser.getRole() != UserRole.ADMIN) {
                throw new WrongRoleException(UserRole.ADMIN);
            }
        }
        return user;
    }

    public List<User> getEnabledUsers(Boolean approved) {
        return userRepository.findAllByApproved(approved)
                .stream().filter(User::getEnabled).toList();
    }

    public List<User> getApprovedSellers() {
        return userRepository.findAllByRoleAndApproved(UserRole.SELLER, true);
    }

    public User createUser(
            String firstName, String lastName,
            String email, String encodedPassword,
            UserRole role
    ) {
        if (this.existsByEmail(email)) {
            throw new AlreadyExistsException("User", "email", email);
        }

        User user = new User(firstName, lastName, email, encodedPassword, role);
        return this.userRepository.save(user);
    }

    public User updateUser(User user) {
        return this.userRepository.save(user);
    }

    public User verifyUser(UUID userId, Boolean approved) {
        if (approved == null) {
            throw new IllegalArgumentException("Expected 'approved' to be true or false");
        }

        User user = this.userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User", userId));
        if (!user.getEnabled()) {
            throw new UserNotConfirmedException(userId);
        }

        if (user.isApproved() != null) {
            throw new IllegalArgumentException("User " + user.getId() + " is already verified");
        }

        user.setApproved(approved);
        return this.userRepository.save(user);
    }
}
