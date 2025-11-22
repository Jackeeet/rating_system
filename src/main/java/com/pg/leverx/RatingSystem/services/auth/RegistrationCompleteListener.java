package com.pg.leverx.RatingSystem.services.auth;

import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

@Component
public class RegistrationCompleteListener implements ApplicationListener<OnRegistrationCompleteEvent> {
    private final RegistrationService registrationService;

    public RegistrationCompleteListener(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @Override
    public void onApplicationEvent(OnRegistrationCompleteEvent event) {
        String confirmationUrlBase = event.getAppUrl() + "/auth/confirm?token=";
        this.registrationService.sendConfirmationLink(event.getUser().id(), confirmationUrlBase);
    }
}
