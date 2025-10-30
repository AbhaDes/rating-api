package com.example.ratingapi.controller;

import com.example.ratingapi.dto.RatingRequest;
import com.example.ratingapi.dto.RatingResponseDTO;
import com.example.ratingapi.security.JwtTokenValidator;
import com.example.ratingapi.service.RatingService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import java.util.Collections;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.context.annotation.ComponentScan;
import com.example.ratingapi.exception.GlobalExceptionHandler;
import org.springframework.context.annotation.Import;
import static org.hamcrest.Matchers.containsString;


@SpringBootTest
@ComponentScan(basePackages = "com.example.ratingapi.security")
@AutoConfigureMockMvc
@Import(GlobalExceptionHandler.class)
public class RatingControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RatingService ratingService;

    @MockBean
    private JwtTokenValidator jwtTokenValidator;

    @Test
    public void testAddRating_WithValidToken_ShouldSucceed() throws Exception {
        // 1. Fake JWT
        String token = "valid.mocked.jwt.token";
        String userId = "mockUser";

        // 2. Mock Authentication result
        Authentication mockAuth = new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());
        Mockito.when(jwtTokenValidator.getAuthentication(token)).thenReturn(mockAuth);

        // 3. Mock service response
        RatingResponseDTO response = new RatingResponseDTO();
        response.setUserId(userId);
        response.setStar(5.0);
        response.setReview("Great!");
        response.setTimestamp("2025-07-28T12:00:00");

        Mockito.when(ratingService.addRating(Mockito.anyString(), Mockito.any())).thenReturn(response);

        // 4. Make request
        mockMvc.perform(post("/assets/test123/ratings")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ \"star\": 5.0, \"review\": \"Great!\", \"assetId\": \"test123\" }"))
                .andExpect(status().isCreated());
    }
    @Test
    public void testAddRating_Unauthorized_NoToken() throws Exception {
        mockMvc.perform(post("/assets/test123/ratings")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{ \"star\": 4.0, \"review\": \"No token attempt\", \"assetId\": \"test123\" }"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser // Simulate authenticated user
    public void testAddRating_Success() throws Exception {
        // Given
        String assetId = "test-asset-id";

        RatingResponseDTO mockResponse = new RatingResponseDTO();
        mockResponse.setStar(4.5);
        mockResponse.setReview("Great asset!");

        when(ratingService.addRating(eq(assetId), any(RatingRequest.class)))
            .thenReturn(mockResponse);

        String requestBody = """
            {
                "star": 4.5,
                "review": "Great asset!"
            }
        """;

        // When / Then
        mockMvc.perform(post("/assets/" + assetId + "/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)
                .header("Authorization", "Bearer dummy-jwt-token"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.star").value(4.5))
                .andExpect(jsonPath("$.review").value("Great asset!"));
    }

    @Test
    @WithMockUser
    public void testAddRating_MissingStar_ShouldReturnBadRequest() throws Exception {
        String requestBody = """
            {
                "review": "Missing star field"
            }
            """;

        mockMvc.perform(post("/assets/asset123/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("star")))
            .andExpect(jsonPath("$.error").value("Validation failed"));
    }
    @Test
    @WithMockUser
    public void testAddRating_ZeroStar_ShouldReturnBadRequest() throws Exception {
        String requestBody = """
            {
                "star": 0,
                "review": "Star cannot be zero"
            }
            """;

        mockMvc.perform(post("/assets/asset123/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Validation failed"))
            .andExpect(jsonPath("$.message").value(containsString("star")));
    }
    @Test
    @WithMockUser
    public void testAddRating_StarTooHigh_ShouldReturnBadRequest() throws Exception {
        String requestBody = """
            {
                "star": 6,
                "review": "Too high star"
            }
            """;

        mockMvc.perform(post("/assets/asset123/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message", containsString("must be less than or equal to 5")));
    }
    @Test
    @WithMockUser
    public void testAddRating_ReviewTooLong_ShouldReturnBadRequest() throws Exception {
        String longReview = "a".repeat(501); // creates a 501-character string
        String requestBody = String.format("""
            {
                "star": 4,
                "review": "%s"
            }
            """, longReview);

        mockMvc.perform(post("/assets/asset123/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message", containsString("must not exceed 500 characters")));
    }
    @Test
    @WithMockUser
    public void testAddRating_EmptyBody_ShouldReturnBadRequest() throws Exception {
        String requestBody = "{}";

        mockMvc.perform(post("/assets/asset123/ratings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message", containsString("must have a value above 0")));
    }

}
