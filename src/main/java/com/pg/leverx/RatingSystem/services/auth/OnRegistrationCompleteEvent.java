package com.pg.leverx.RatingSystem.services.auth;

import com.pg.leverx.RatingSystem.dtos.user.UserResponse;
import org.springframework.context.ApplicationEvent;

public class OnRegistrationCompleteEvent extends ApplicationEvent {
    private final String appUrl;
    private final UserResponse user;

    public OnRegistrationCompleteEvent(UserResponse user, String appUrl) {
        super(user);
        this.user = user;
        this.appUrl = appUrl;
    }

    public String getAppUrl() {
        return appUrl;
    }

    public UserResponse getUser() {
        return user;
    }
}
