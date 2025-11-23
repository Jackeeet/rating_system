package com.pg.leverx.RatingSystem.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.icegreen.greenmail.store.FolderException;
import com.icegreen.greenmail.util.GreenMail;
import com.icegreen.greenmail.util.ServerSetup;
import com.pg.leverx.RatingSystem.config.*;
import com.pg.leverx.RatingSystem.dtos.generic.MessageResponse;
import jakarta.mail.internet.MimeMessage;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@WebAppConfiguration
@ContextConfiguration(classes = {
        AppConfig.class, TestJpaConfig.class,
        WebMvcConfig.class, SecurityConfig.class,
        TestCacheConfig.class, TestMailConfig.class
})
@Transactional
public class EmailIntegrationTests {
    private static final String REGISTRATION_ENDPOINT = "/auth/register";
    private static final String PWD_RESET_ENDPOINT = "/auth/forgot_password";

    private static String getConfirmationMessage(String email) {
        return "Registration successful! Please check " + email + " for a link to confirm your profile.";
    }

    private static String getPasswordResetMessage(String email) {
        return "Password reset code sent to " + email + ". Please check your inbox";
    }

    private static GreenMail greenMail;

    @BeforeAll
    public static void setUpClass() {
        greenMail = new GreenMail(ServerSetup.SMTP);
        greenMail.start();
    }

    @AfterAll
    public static void tearDownClass() {
        greenMail.stop();
    }

    @Autowired
    private WebApplicationContext webApplicationContext;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private MockMvc mockMvc;


    @BeforeEach
    void setup() throws FolderException {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        greenMail.purgeEmailFromAllMailboxes();
    }

    @Test
    public void registerEndpoint_whenRegistered_sendsConfirmationEmail() throws Exception {
        String email = "new.user@example.com";
        String regData = """
                        {
                            "firstName": "New",
                            "lastName": "User",
                            "email": "%s",
                            "password": "Pass1234"
                        }
                """.formatted(email);

        MvcResult result = mockMvc.perform(
                        post(REGISTRATION_ENDPOINT).contentType(MediaType.APPLICATION_JSON).content(regData)
                )
                .andExpect(status().isAccepted())
                .andReturn();
        MessageResponse message = objectMapper.readValue(
                result.getResponse().getContentAsString(), MessageResponse.class
        );

        MimeMessage[] messages = greenMail.getReceivedMessages();
        assertEquals(1, messages.length);
        assertEquals("Rating System: Confirm Registration", messages[0].getSubject());
        assertEquals(getConfirmationMessage(email), message.message());
    }

    @Test
    @Sql(scripts = {"/sql/insert_unconfirmed_user.sql"})
    public void registerEndpoint_whenReregisteredDisabledUser_sendsConfirmationEmail() throws Exception {
        String email = "unconfirmed@example.com";
        String regData = """
                        {
                            "firstName": "New",
                            "lastName": "User",
                            "email": "%s",
                            "password": "Pass1234"
                        }
                """.formatted(email);

        MvcResult result = mockMvc.perform(
                        post(REGISTRATION_ENDPOINT).contentType(MediaType.APPLICATION_JSON).content(regData)
                )
                .andExpect(status().isAccepted())
                .andReturn();
        MessageResponse message = objectMapper.readValue(
                result.getResponse().getContentAsString(), MessageResponse.class
        );

        MimeMessage[] messages = greenMail.getReceivedMessages();
        assertEquals(1, messages.length);
        assertEquals("Rating System: Confirm Registration", messages[0].getSubject());
        assertEquals(getConfirmationMessage(email), message.message());
    }

    @Test
    @Sql(scripts = {"/sql/insert_one_seller.sql"})
    public void registerEndpoint_whenFailedToRegister_doesNotSendEmail() throws Exception {
        String existingEmail = "mail@example.com";
        String regData = """
                        {
                            "firstName": "Existing",
                            "lastName": "User",
                            "email": "%s",
                            "password": "Pass1234"
                        }
                """.formatted(existingEmail);

        mockMvc.perform(
                post(REGISTRATION_ENDPOINT).contentType(MediaType.APPLICATION_JSON).content(regData)
        ).andExpect(status().isBadRequest());

        MimeMessage[] messages = greenMail.getReceivedMessages();
        assertEquals(0, messages.length);
    }


    @Test
    @Sql(scripts = {"/sql/insert_one_seller.sql"})
    public void passwordResetEndpoint_whenExistingEmail_sendsPasswordResetEmail() throws Exception {
        String existingEmail = "mail@example.com";
        String regData = """
                        {
                            "email":  "%s"
                        }
                """.formatted(existingEmail);

        MvcResult result = mockMvc.perform(
                        post(PWD_RESET_ENDPOINT).contentType(MediaType.APPLICATION_JSON).content(regData)
                )
                .andExpect(status().isAccepted())
                .andReturn();
        MessageResponse message = objectMapper.readValue(
                result.getResponse().getContentAsString(), MessageResponse.class
        );

        MimeMessage[] messages = greenMail.getReceivedMessages();
        assertEquals(1, messages.length);
        assertEquals("Rating System: Confirm Password Reset", messages[0].getSubject());
        assertEquals(getPasswordResetMessage(existingEmail), message.message());
    }

    @Test
    public void passwordResetEndpoint_whenNonExistentEmail_doesNotSendEmail() throws Exception {
        String nonexistentEmail = "nonexistent.user@example.com";
        String regData = """
                        {
                            "email": "%s"
                        }
                """.formatted(nonexistentEmail);

        MvcResult result = mockMvc.perform(
                        post(PWD_RESET_ENDPOINT).contentType(MediaType.APPLICATION_JSON).content(regData)
                )
                .andExpect(status().isAccepted())
                .andReturn();
        MessageResponse message = objectMapper.readValue(
                result.getResponse().getContentAsString(), MessageResponse.class
        );

        MimeMessage[] messages = greenMail.getReceivedMessages();
        assertEquals(0, messages.length);
        assertEquals(getPasswordResetMessage(nonexistentEmail), message.message());
    }
}
