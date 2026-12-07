package com.amincars;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.amincars.domain.user.AccountStatus;
import com.amincars.repository.UserAccountRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AuthApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserAccountRepository userRepository;

    @Test
    void registerAndLogin() throws Exception {
        String email = "test" + System.currentTimeMillis() + "@example.com";
        String body = String.format("{\"email\":\"%s\",\"password\":\"Password123!\",\"fullName\":\"Test User\"}", email);
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        // Activate the account for testing
        activateAccount(email);

        String login = String.format("{\"email\":\"%s\",\"password\":\"Password123!\"}", email);
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(login))
                .andExpect(status().isOk());
    }

    @Test
    void protectedEndpointWithoutAuth() throws Exception {
        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isForbidden());
    }

    @Test
    void loginWithInvalidCredentials_returns401() throws Exception {
        String body = "{\"email\":\"nonexistent@example.com\",\"password\":\"Password123!\"}";
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("AUTHENTICATION_FAILED"))
                .andExpect(jsonPath("$.message").value("Invalid credentials"));
    }

    @Test
    void loginWithWrongPassword_returns401() throws Exception {
        // Register a user first
        String email = "test" + System.currentTimeMillis() + "@example.com";
        String registerBody = String.format("{\"email\":\"%s\",\"password\":\"Password123!\",\"fullName\":\"Test User\"}", email);
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isOk());

        activateAccount(email);

        // Try login with wrong password
        String loginBody = String.format("{\"email\":\"%s\",\"password\":\"WrongPassword123!\"}", email);
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("AUTHENTICATION_FAILED"))
                .andExpect(jsonPath("$.message").value("Invalid credentials"));
    }

    @Test
    void registerWithDuplicateEmail_returns409() throws Exception {
        String email = "duplicate" + System.currentTimeMillis() + "@example.com";
        String body = String.format("{\"email\":\"%s\",\"password\":\"Password123!\",\"fullName\":\"Test User\"}", email);

        // First registration succeeds
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        // Second registration with same email should fail with 409
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("EMAIL_ALREADY_REGISTERED"))
                .andExpect(jsonPath("$.message").value("Email already registered"));
    }

    @Test
    void loginWithInactiveAccount_returns401() throws Exception {
        String email = "inactive" + System.currentTimeMillis() + "@example.com";
        String body = String.format("{\"email\":\"%s\",\"password\":\"Password123!\",\"fullName\":\"Test User\"}", email);

        // Register but don't activate (account stays PENDING_VERIFICATION)
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        // Try to login - should fail with 401
        String login = String.format("{\"email\":\"%s\",\"password\":\"Password123!\"}", email);
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(login))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errorCode").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.message").value("Account not active"));
    }

    @Test
    void loginWithMalformedRequest_returns400() throws Exception {
        String body = "{\"email\":\"not-an-email\",\"password\":\"short\"}";
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Test
    void registerWithMalformedRequest_returns400() throws Exception {
        String body = "{\"email\":\"not-an-email\",\"password\":\"short\"}";
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Transactional
    void activateAccount(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            user.changeStatus(AccountStatus.ACTIVE);
            userRepository.save(user);
        });
    }
}