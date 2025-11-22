package com.pg.leverx.RatingSystem.controllers.auth;

import com.pg.leverx.RatingSystem.dtos.auth.EmailRequest;
import com.pg.leverx.RatingSystem.dtos.auth.LoginRequest;
import com.pg.leverx.RatingSystem.dtos.auth.LoginResponse;
import com.pg.leverx.RatingSystem.dtos.auth.PasswordResetRequest;
import com.pg.leverx.RatingSystem.dtos.generic.MessageResponse;
import com.pg.leverx.RatingSystem.services.auth.LoginService;
import com.pg.leverx.RatingSystem.services.auth.OnRegistrationCompleteEvent;
import com.pg.leverx.RatingSystem.dtos.user.UserRequest;
import com.pg.leverx.RatingSystem.dtos.user.UserResponse;
import com.pg.leverx.RatingSystem.services.auth.PasswordResetService;
import com.pg.leverx.RatingSystem.services.auth.RegistrationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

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
    public MessageResponse register(@Valid @RequestBody UserRequest userRequest, HttpServletRequest request) {
        UserResponse created = this.registrationService.registerSeller(userRequest);
        String appUrl = "http://" + request.getServerName() + ":" + request.getServerPort() + request.getContextPath();
        eventPublisher.publishEvent(new OnRegistrationCompleteEvent(created, appUrl));
        return new MessageResponse(
                "Registration successful! Please check " + created.email() + " for a link to confirm your profile."
        );
    }

    @GetMapping("/confirm")
    public UserResponse confirmProfile(@RequestParam String token) {
        return this.registrationService.confirmRegistration(token);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest loginRequest) {
        return this.loginService.login(loginRequest.email(), loginRequest.password());
    }

    @PostMapping("/forgot_password")
    public MessageResponse sendPasswordResetCode(@Valid @RequestBody EmailRequest email) {
        return this.passwordResetService.sendPasswordResetCode(email.email());
    }

    @PostMapping("/reset")
    public MessageResponse resetPassword(@Valid @RequestBody PasswordResetRequest passwordResetRequest) {
        return this.passwordResetService.resetPassword(
                passwordResetRequest.resetCode(), passwordResetRequest.newPassword()
        );
    }
}
