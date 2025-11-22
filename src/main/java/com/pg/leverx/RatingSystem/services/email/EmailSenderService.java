package com.pg.leverx.RatingSystem.services.email;

import org.springframework.stereotype.Service;

@Service
public class EmailSenderService {
    public void sendEmail(String recipientAddress, String subject, String message) {
        System.out.println("Sending email to " + recipientAddress);
        System.out.println("Subject: " + subject);
        System.out.println(message);
    }
}
