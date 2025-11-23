package com.pg.leverx.RatingSystem.config;

import com.pg.leverx.RatingSystem.security.jwt.JwtRequestFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Autowired
    UserDetailsService userDetailsService;

    @Autowired
    private JwtRequestFilter jwtRequestFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e.authenticationEntryPoint(
                        ((request, response, authException) ->
                                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, authException.getMessage())
                        ))
                )
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth ->
                        auth
                                .requestMatchers("/auth/*").permitAll()
                                .requestMatchers("/users", "/users/*/verify").hasRole("ADMIN")
                                .requestMatchers("/users/sellers", "/users/sellers/ratings", "/users/sellers/*/rating").permitAll()
                                .requestMatchers("/users/*").permitAll()

                                .requestMatchers(HttpMethod.GET, "/users/*/comments", "/users/*/comments/*").permitAll()
                                .requestMatchers(HttpMethod.POST, "/users/*/comments", "/users/new/comments").permitAll()
                                .requestMatchers(HttpMethod.PUT, "/users/*/comments/*").authenticated()
                                .requestMatchers(HttpMethod.DELETE, "/users/*/comments/*").authenticated()
                                .requestMatchers(HttpMethod.PATCH, "/users/*/comments/*/verify").hasRole("ADMIN")

                                .requestMatchers(HttpMethod.GET, "/object", "/object/*").permitAll()
                                .requestMatchers(HttpMethod.POST, "/object").hasRole("SELLER")
                                .requestMatchers(HttpMethod.PUT, "/object/*").hasRole("SELLER")
                                .requestMatchers(HttpMethod.DELETE, "/object/*").hasRole("SELLER")

                                .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
