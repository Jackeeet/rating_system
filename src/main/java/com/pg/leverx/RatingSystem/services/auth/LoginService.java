package com.pg.leverx.RatingSystem.services.auth;

import com.pg.leverx.RatingSystem.dtos.auth.LoginResponse;
import com.pg.leverx.RatingSystem.exceptions.auth.UserNotConfirmedException;
import com.pg.leverx.RatingSystem.security.jwt.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

@Service
public class LoginService {
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final AuthenticationManager authManager;

    public LoginService(
            UserDetailsService userDetailsService, JwtService jwtService, AuthenticationManager authManager
    ) {
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.authManager = authManager;
    }

    public LoginResponse login(String email, String password) {
        try {
            this.authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password)
            );

            String jwt = jwtService.generateToken(userDetailsService.loadUserByUsername(email));
            return new LoginResponse(jwt);
        } catch (DisabledException de) {
            throw new UserNotConfirmedException();
        } catch (AuthenticationException ae) {
            throw new BadCredentialsException("Invalid email or password");
        }
    }
}
