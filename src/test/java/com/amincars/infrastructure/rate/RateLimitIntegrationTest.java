package com.amincars.infrastructure.rate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "amincars.rate-limit.auth.requests=3",
    "amincars.rate-limit.auth.duration-minutes=1",
    "amincars.rate-limit.admin.requests=3",
    "amincars.rate-limit.admin.duration-minutes=1",
    "amincars.rate-limit.api.requests=1000",
    "amincars.rate-limit.api.duration-minutes=1"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class RateLimitIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void authEndpoint_rateLimited_returns429WhenExceeded() throws Exception {
        // Use valid payload that passes validation but fails auth
        String body = "{\"email\":\"test@example.com\",\"password\":\"Password123!\"}";

        // Make requests up to the limit (3) - expect 401 for invalid credentials
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isUnauthorized());
        }

        // Next request should be rate limited (429)
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isTooManyRequests())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("RATE_LIMIT_EXCEEDED"));
    }

    @Test
    void authEndpoint_rateLimited_differentIPsHaveSeparateBuckets() throws Exception {
        String body = "{\"email\":\"test@example.com\",\"password\":\"Password123!\"}";

        // Exhaust limit for one IP
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body)
                            .header("X-Forwarded-For", "192.168.1.100"))
                    .andExpect(status().isUnauthorized());
        }

        // Same IP should be rate limited
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .header("X-Forwarded-For", "192.168.1.100"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.error").value("RATE_LIMIT_EXCEEDED"));

        // Different IP should NOT be rate limited
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .header("X-Forwarded-For", "192.168.1.200"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authEndpoint_rateLimited_usesXRealIPHeader() throws Exception {
        String body = "{\"email\":\"test@example.com\",\"password\":\"Password123!\"}";

        // Exhaust limit using X-Real-IP
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body)
                            .header("X-Real-IP", "10.10.10.10"))
                    .andExpect(status().isUnauthorized());
        }

        // Same IP should be rate limited
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body)
                        .header("X-Real-IP", "10.10.10.10"))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    void apiEndpoint_notRateLimitedUnderNormalUsage() throws Exception {
        // API endpoints have high limits (1000 in test config)
        // Normal usage should not hit rate limit
        for (int i = 0; i < 10; i++) {
            mockMvc.perform(get("/api/v1/vehicles")
                            .header("X-Forwarded-For", "172.16.0.1"))
                    .andExpect(status().isForbidden());
        }
    }

    @Test
    void authEndpoint_rateLimited_returnsProperErrorFormat() throws Exception {
        String body = "{\"email\":\"test@example.com\",\"password\":\"Password123!\"}";

        // Exhaust limit
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isUnauthorized());
        }

        // Verify 429 response format
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isTooManyRequests())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.error").value("RATE_LIMIT_EXCEEDED"))
                .andExpect(jsonPath("$.message").value("Too many requests. Please try again later."));
    }

    @Test
    void authEndpoint_registerRateLimited() throws Exception {
        // Exhaust limit - we don't care about the response code for first 3 requests
        // as long as they consume rate limit tokens
        for (int i = 0; i < 3; i++) {
            String uniqueEmail = "test" + i + "@example.com";
            String regBody = String.format("{\"email\":\"%s\",\"password\":\"Password123!\",\"fullName\":\"Test User\"}", uniqueEmail);
            mockMvc.perform(post("/api/v1/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(regBody));
        }

        // Next request should be rate limited (429)
        String body = "{\"email\":\"test@example.com\",\"password\":\"Password123!\",\"fullName\":\"Test User\"}";
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.error").value("RATE_LIMIT_EXCEEDED"));
    }
}