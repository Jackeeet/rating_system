package com.pg.leverx.RatingSystem.services.auth;

import com.pg.leverx.RatingSystem.dtos.user.UserRequest;
import com.pg.leverx.RatingSystem.dtos.user.UserResponse;
import com.pg.leverx.RatingSystem.exceptions.AlreadyExistsException;
import com.pg.leverx.RatingSystem.exceptions.auth.ExpiredTokenException;
import com.pg.leverx.RatingSystem.exceptions.auth.InvalidTokenException;
import com.pg.leverx.RatingSystem.exceptions.email.EmailSendException;
import com.pg.leverx.RatingSystem.mappers.user.UserMapper;
import com.pg.leverx.RatingSystem.models.user.User;
import com.pg.leverx.RatingSystem.models.user.UserRole;
import com.pg.leverx.RatingSystem.services.auth.tokens.ConfirmationToken;
import com.pg.leverx.RatingSystem.services.auth.tokens.ConfirmationTokenCache;
import com.pg.leverx.RatingSystem.services.email.EmailSenderService;
import com.pg.leverx.RatingSystem.builders.UserBuilder;
import com.pg.leverx.RatingSystem.services.user.UserService;
import jakarta.mail.MessagingException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class RegistrationService {
    private final ConfirmationTokenCache confirmationTokenCache;
    private final UserService userService;
    private final UserBuilder userBuilder;
    private final UserMapper userMapper;
    private final EmailSenderService emailSenderService;

    public RegistrationService(
            ConfirmationTokenCache confirmationTokenCache,
            UserService userService,
            UserBuilder userBuilder,
            UserMapper userMapper,
            EmailSenderService emailSenderService
    ) {
        this.confirmationTokenCache = confirmationTokenCache;
        this.userService = userService;
        this.userBuilder = userBuilder;
        this.userMapper = userMapper;
        this.emailSenderService = emailSenderService;
    }

    public UserResponse registerSeller(UserRequest userRequest) {
        // if a user with this email is already registered, but not enabled, this means
        // they have not gone through the confirmation link. This may happen because the link
        // expired, so the user is trying to re-register to get a new confirmation link.
        // In this case, we can update the existing record and re-trigger the registration event.
        if (this.userService.existsByEmail(userRequest.email())) {
            User existingUser = this.userService.tryGetByEmail(userRequest.email());
            if (existingUser.getEnabled()) {
                throw new AlreadyExistsException("User", "email", userRequest.email());
            }
            User user = this.userBuilder.updateFromRequest(existingUser, userRequest);
            return this.userMapper.toUserResponse(user);
        }

        // if the user with this email does not exist, we create a new one.
        User user = this.userBuilder.fromRequest(userRequest, UserRole.SELLER);
        return this.userMapper.toUserResponse(user);
    }

    @Retryable(value = EmailSendException.class, maxAttempts = 5, backoff = @Backoff(delay = 10000L))
    public void sendConfirmationLink(UUID userId, String confirmationUrlBase) {
        User user = this.userService.tryGetById(userId);
        ConfirmationToken token = this.createConfirmationToken(userId);

        String subject = "Confirm Registration";
        List<String> message = new ArrayList<>();
        message.add("Thank you for registering!");
        message.add("Please follow this link to confirm your account:");
        message.add(this.emailSenderService.toHtmlLink(confirmationUrlBase + token.getToken()));
        message.add("This link will be active for 24 hours.");

        try {
            this.emailSenderService.sendEmail(user.getEmail(), subject, message);
        } catch (MessagingException e) {
            throw new EmailSendException(e.getMessage());
        }
    }

    public UserResponse confirmRegistration(String token) {
        ConfirmationToken confirmationToken = this.confirmationTokenCache.getToken(token)
                .orElseThrow(() -> new InvalidTokenException(token));
        this.confirmationTokenCache.deleteToken(token);
        if (confirmationToken.isExpired()) {
            throw new ExpiredTokenException(confirmationToken.getId());
        }

        User seller = this.userService.tryGetSeller(confirmationToken.getUserId());
        seller.setEnabled(true);
        return this.userMapper.toUserResponse(this.userService.updateUser(seller));
    }

    private ConfirmationToken createConfirmationToken(UUID userId) {
        ConfirmationToken confirmationToken = new ConfirmationToken(userId);
        this.confirmationTokenCache.saveToken(confirmationToken);
        return confirmationToken;
    }
}
