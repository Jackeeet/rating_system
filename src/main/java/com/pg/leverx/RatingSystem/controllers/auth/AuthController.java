package com.pg.leverx.RatingSystem.controllers.auth;

import com.pg.leverx.RatingSystem.dtos.auth.EmailRequest;
import com.pg.leverx.RatingSystem.dtos.auth.LoginRequest;
import com.pg.leverx.RatingSystem.dtos.auth.JwtResponse;
import com.pg.leverx.RatingSystem.dtos.auth.PasswordResetRequest;
import com.pg.leverx.RatingSystem.dtos.generic.MessageResponse;
import com.pg.leverx.RatingSystem.services.auth.LoginService;
import com.pg.leverx.RatingSystem.services.auth.OnRegistrationCompleteEvent;
import com.pg.leverx.RatingSystem.dtos.user.UserRequest;
import com.pg.leverx.RatingSystem.dtos.user.UserResponse;
import com.pg.leverx.RatingSystem.services.auth.PasswordResetService;
import com.pg.leverx.RatingSystem.services.auth.RegistrationService;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@Validated
@RequestMapping("/auth")
public class AuthController {
    private final LoginService loginService;
    private final RegistrationService registrationService;
    private final PasswordResetService passwordResetService;
    private final ApplicationEventPublisher eventPublisher;

    public AuthController(
            LoginService loginService,
            RegistrationService registrationService,
            PasswordResetService passwordResetService,
            ApplicationEventPublisher eventPublisher
    ) {
        this.loginService = loginService;
        this.registrationService = registrationService;
        this.passwordResetService = passwordResetService;
        this.eventPublisher = eventPublisher;
    }

    @PostMapping("/register")
    public ResponseEntity<MessageResponse> register(@Valid @RequestBody UserRequest userRequest, HttpServletRequest request) {
        UserResponse created = this.registrationService.registerSeller(userRequest);
        String appUrl = "http://" + request.getServerName() + ":" + request.getServerPort() + request.getContextPath();
        eventPublisher.publishEvent(new OnRegistrationCompleteEvent(created, appUrl));
        return ResponseEntity.accepted().body(new MessageResponse(
                "Registration successful! Please check " + created.email() + " for a link to confirm your profile."
        ));
    }

    @GetMapping("/confirm")
    public ResponseEntity<UserResponse> confirmProfile(@RequestParam String token) {
        UserResponse user = this.registrationService.confirmRegistration(token);
        URI location = URI.create("/users/" + user.id());
        return ResponseEntity.created(location).body(user);
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        JwtResponse jwt = this.loginService.login(loginRequest.email(), loginRequest.password());
        return ResponseEntity.ok(jwt);
    }

    @PostMapping("/forgot_password")
    public ResponseEntity<MessageResponse> sendPasswordResetCode(@Valid @RequestBody EmailRequest email) {
        try {
            passwordResetService.sendPasswordResetCode(email.email());
            return ResponseEntity.accepted().body(new MessageResponse(
                    "Password reset code sent to " + email.email() + ". Please check your inbox"
            ));
        } catch (MessagingException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new MessageResponse(
                    "Could not send the password reset email. Please try again later."
            ));
        }
    }

    @PostMapping("/reset")
    public ResponseEntity<MessageResponse> resetPassword(@Valid @RequestBody PasswordResetRequest passwordResetRequest) {
        return ResponseEntity.ok(this.passwordResetService.resetPassword(
                passwordResetRequest.resetCode(), passwordResetRequest.newPassword()
        ));
    }
}
