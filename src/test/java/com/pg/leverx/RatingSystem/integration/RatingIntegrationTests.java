package com.pg.leverx.RatingSystem.integration;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pg.leverx.RatingSystem.config.AppConfig;
import com.pg.leverx.RatingSystem.config.TestJpaConfig;
import com.pg.leverx.RatingSystem.config.WebMvcConfig;
import com.pg.leverx.RatingSystem.dtos.rating.RatingResponse;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@WebAppConfiguration
@ContextConfiguration(classes = {AppConfig.class, TestJpaConfig.class, WebMvcConfig.class})
@Transactional
public class RatingIntegrationTests {
    @Autowired
    private WebApplicationContext webApplicationContext;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private MockMvc mockMvc;

    private static String getSellerEndpoint(UUID sellerId) {
        return "/users/sellers/" + sellerId + "/rating";
    }

    private static String getSellersEndpoints() {
        return "/users/sellers/ratings";
    }

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void getSellerRating_whenUserNotFound_returnsNotFoundStatus() throws Exception {
        mockMvc.perform(get(getSellerEndpoint(UUID.randomUUID()))).andExpect(status().isNotFound());
    }

    @Test
    @Sql("/sql/insert_one_admin.sql")
    void getSellerRating_whenUserNotSeller_returnsBadRequestStatus() throws Exception {
        UUID adminId = UUID.fromString("3277e8f2-79e8-4ce6-b1a3-22cc15d976fc");
        mockMvc.perform(get(getSellerEndpoint(adminId))).andExpect(status().isBadRequest());
    }

    @Test
    @Sql("/sql/insert_one_seller.sql")
    void getSellerRating_whenSellerHasNoComments_returnsZeroRatingZeroComments() throws Exception {
        UUID sellerId = UUID.fromString("3277e8f2-79e8-4ce6-b1a3-22cc15d976fc");

        MvcResult result = mockMvc.perform(get(getSellerEndpoint(sellerId)))
                .andExpect(status().isOk())
                .andReturn();
        RatingResponse rr = objectMapper.readValue(
                result.getResponse().getContentAsString(), RatingResponse.class
        );

        assertEquals(sellerId, rr.user().id());
        assertEquals(0.0, rr.rating());
        assertEquals(0, rr.commentCount());
    }

    @Test
    @Sql(scripts = {"/sql/insert_one_seller.sql", "/sql/insert_one_valid_comment.sql"})
    void getSellerRating_whenSellerHasOneComment_returnsCommentRatingOneComment() throws Exception {
        UUID sellerId = UUID.fromString("3277e8f2-79e8-4ce6-b1a3-22cc15d976fc");

        MvcResult result = mockMvc.perform(get(getSellerEndpoint(sellerId)))
                .andExpect(status().isOk())
                .andReturn();
        RatingResponse rr = objectMapper.readValue(
                result.getResponse().getContentAsString(), RatingResponse.class
        );

        assertEquals(sellerId, rr.user().id());
        assertEquals(5.0, rr.rating());
        assertEquals(1, rr.commentCount());
    }

    @Test
    @Sql(scripts = {"/sql/insert_one_seller.sql", "/sql/insert_many_valid_comments.sql"})
    void getSellerRating_whenSellerHasNValidComments_returnsAvgRatingNComments() throws Exception {
        UUID sellerId = UUID.fromString("3277e8f2-79e8-4ce6-b1a3-22cc15d976fc");

        MvcResult result = mockMvc.perform(get(getSellerEndpoint(sellerId)))
                .andExpect(status().isOk())
                .andReturn();
        RatingResponse rr = objectMapper.readValue(
                result.getResponse().getContentAsString(), RatingResponse.class
        );

        assertEquals(sellerId, rr.user().id());
        assertEquals(3.75, rr.rating());
        assertEquals(4, rr.commentCount());
    }

    @Test
    @Sql("/sql/insert_one_admin.sql")
    void getSellersRatings_whenNoValidSellers_returnsEmptyList() throws Exception {
        MvcResult result = mockMvc.perform(get(getSellersEndpoints()))
                .andExpect(status().isOk())
                .andReturn();
        List<RatingResponse> rr = objectMapper.readValue(
                result.getResponse().getContentAsString(), new TypeReference<>() {
                }
        );

        assertNotNull(rr);
        assertEquals(0, rr.size());
    }

    @Test
    @Sql(scripts = {"/sql/insert_one_admin.sql", "/sql/insert_sellers_zero_one_many_comments.sql"})
    void getSellersRatings_whenDifferentNumberOfValidComments_returnsCorrectRatings() throws Exception {
        MvcResult result = mockMvc.perform(get(getSellersEndpoints()))
                .andExpect(status().isOk())
                .andReturn();
        List<RatingResponse> rr = objectMapper.readValue(
                result.getResponse().getContentAsString(), new TypeReference<List<RatingResponse>>() {
                }
        ).stream().sorted(Comparator.comparing(r -> r.user().id())).toList();

        assertEquals(3, rr.size());

        assertEquals(3.0, rr.getFirst().rating());
        assertEquals(3, rr.getFirst().commentCount());

        assertEquals(4.0, rr.get(1).rating());
        assertEquals(1, rr.get(1).commentCount());

        assertEquals(0.0, rr.getLast().rating());
        assertEquals(0, rr.getLast().commentCount());
    }
}