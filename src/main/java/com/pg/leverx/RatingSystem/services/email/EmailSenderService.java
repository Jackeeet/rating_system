package com.pg.leverx.RatingSystem.services.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmailSenderService {
    private final JavaMailSender mailSender;
    private static final String FROM_ADDRESS = "rating-system.noreply@example.com";

    public EmailSenderService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendEmail(String recipientAddress, String subject, List<String> text) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper mailMessage = new MimeMessageHelper(message, true, "UTF-8");
        mailMessage.setFrom(FROM_ADDRESS);
        mailMessage.setTo(recipientAddress);
        mailMessage.setSubject("Rating System: " + subject);
        mailMessage.setText(toHtml(text), true);
        this.mailSender.send(message);
    }

    public String toHtmlLink(String textLink) {
        return "<a href='" + textLink + "'>" + textLink + "</a>";
    }

    private String toHtml(List<String> message) {
        StringBuilder builder = new StringBuilder(
                """
                           <html>
                               <body>
                                   <div>
                        """
        );
        for (String line : message) {
            builder.append(line).append("<br/>");
        }
        builder.append(
                """
                                   </div>
                               </body>
                           </html>
                        """
        );
        return builder.toString();
    }
}
