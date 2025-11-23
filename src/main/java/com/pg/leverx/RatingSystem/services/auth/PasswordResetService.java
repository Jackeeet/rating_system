package com.pg.leverx.RatingSystem.services.auth;

import com.pg.leverx.RatingSystem.dtos.generic.MessageResponse;
import com.pg.leverx.RatingSystem.exceptions.auth.ExpiredTokenException;
import com.pg.leverx.RatingSystem.exceptions.auth.InvalidTokenException;
import com.pg.leverx.RatingSystem.models.user.User;
import com.pg.leverx.RatingSystem.services.auth.tokens.PasswordResetToken;
import com.pg.leverx.RatingSystem.services.auth.tokens.PasswordResetTokenCache;
import com.pg.leverx.RatingSystem.services.email.EmailSenderService;
import com.pg.leverx.RatingSystem.services.user.UserService;
import jakarta.mail.MessagingException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class PasswordResetService {
    private final PasswordResetTokenCache passwordResetTokenCache;
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;
    private final EmailSenderService emailSenderService;

    public PasswordResetService(
            PasswordResetTokenCache passwordResetTokenCache,
            PasswordEncoder passwordEncoder,
            UserService userService,
            EmailSenderService emailSenderService
    ) {
        this.passwordResetTokenCache = passwordResetTokenCache;
        this.passwordEncoder = passwordEncoder;
        this.userService = userService;
        this.emailSenderService = emailSenderService;
    }

    public void sendPasswordResetCode(String email) throws MessagingException {
        if (this.userService.existsByEmail(email)) {
            User user = this.userService.tryGetByEmail(email);
            PasswordResetToken resetCode = this.createPasswordResetToken(user.getId());

            String subject = "Confirm Password Reset";
            List<String> message = new ArrayList<>();
            message.add("Your password reset code is:");
            message.add(resetCode.getToken());
            message.add("This code will be active for 15 minutes.");
            message.add("If you did not request a password reset, please ignore this message.");
            this.emailSenderService.sendEmail(email, subject, message);
        }
    }

    public MessageResponse resetPassword(String resetCode, String newPassword) {
        PasswordResetToken resetToken = this.passwordResetTokenCache.getToken(resetCode)
                .orElseThrow(() -> new InvalidTokenException(resetCode));

        this.passwordResetTokenCache.deleteToken(resetToken.getToken());
        if (resetToken.isExpired()) {
            throw new ExpiredTokenException(resetToken.getId());
        }

        User user = this.userService.tryGetById(resetToken.getUserId());
        user.setPassword(this.passwordEncoder.encode(newPassword));
        this.userService.updateUser(user);
        return new MessageResponse("Password reset successfully");
    }

    private PasswordResetToken createPasswordResetToken(UUID userId) {
        PasswordResetToken passwordResetToken = new PasswordResetToken(userId);
        this.passwordResetTokenCache.saveToken(passwordResetToken);
        return passwordResetToken;
    }
}
