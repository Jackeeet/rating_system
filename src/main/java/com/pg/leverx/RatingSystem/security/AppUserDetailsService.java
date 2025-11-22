package com.pg.leverx.RatingSystem.security;

import com.pg.leverx.RatingSystem.models.user.User;
import com.pg.leverx.RatingSystem.repositories.user.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AppUserDetailsService implements UserDetailsService {
    private final UserRepository repository;

    public AppUserDetailsService(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = this.repository.findByEmail(username).orElseThrow(
                () -> new UsernameNotFoundException("User with email " + username + " not found")
        );
        return new AppUserDetails(user);
    }
}
