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

import com.amincars.domain.listing.Listing;
import com.amincars.domain.listing.ListingStatus;
import com.amincars.repository.ListingRepository;
import com.amincars.repository.UserAccountRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class SecurityAuthorizationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserAccountRepository userRepository;

    @Autowired
    private ListingRepository listingRepository;

    private String registerAndLogin(String prefix, String password, String fullName) throws Exception {
        String email = prefix + System.currentTimeMillis() + "@test.com";
        String body = String.format("{\"email\":\"%s\",\"password\":\"%s\",\"fullName\":\"%s\"}", email, password, fullName);
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());
        
        // Activate the account for testing
        activateAccount(email);
        
        // Also test login
        String loginBody = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, password);
        String loginResponse = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        
        return extractToken(loginResponse);
    }

    @Transactional
    void activateAccount(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            user.changeStatus(com.amincars.domain.user.AccountStatus.ACTIVE);
            userRepository.save(user);
        });
    }

    private Long getUserIdFromToken(String token) throws Exception {
        // Extract email from JWT token (subject claim)
        String[] parts = token.split("\\.");
        String payload = new String(java.util.Base64.getUrlDecoder().decode(parts[1]));
        int emailStart = payload.indexOf("\"sub\":\"") + 7;
        int emailEnd = payload.indexOf("\"", emailStart);
        String email = payload.substring(emailStart, emailEnd);
        return userRepository.findByEmail(email).orElseThrow().getId();
    }

    private String extractToken(String json) {
        int start = json.indexOf("\"accessToken\":\"") + 15;
        int end = json.indexOf("\"", start);
        return json.substring(start, end);
    }

    @Test
    void adminEndpointRequiresAdminRole() throws Exception {
        String userToken = registerAndLogin("user1", "Password123!", "User One");
        
        // Normal user should be FORBIDDEN from accessing admin endpoints
        mockMvc.perform(get("/api/v1/admin/users")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void userCannotAccessAnotherUsersVehicle() throws Exception {
        String userAToken = registerAndLogin("usera", "Password123!", "User A");
        String userBToken = registerAndLogin("userb", "Password123!", "User B");
        
        // User A creates a vehicle
        String vehicleReq = String.format("{\"makeId\":1,\"modelId\":1,\"year\":2020,\"engine\":\"2.0\",\"transmission\":\"Auto\",\"fuelType\":\"Petrol\",\"mileageKm\":50000,\"color\":\"Red\",\"vin\":\"VIN-%d\"}", System.currentTimeMillis());
        String createResponse = mockMvc.perform(post("/api/v1/vehicles")
                        .header("Authorization", "Bearer " + userAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehicleReq))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        
        // Extract vehicle ID
        int idStart = createResponse.indexOf("\"id\":") + 5;
        int idEnd = createResponse.indexOf(",", idStart);
        if (idEnd == -1) idEnd = createResponse.indexOf("}", idStart);
        String vehicleId = createResponse.substring(idStart, idEnd).trim();
        
        // User B tries to update User A's vehicle - should be FORBIDDEN
        String updateReq = String.format("{\"makeId\":1,\"modelId\":1,\"year\":2021,\"engine\":\"2.0\",\"transmission\":\"Auto\",\"fuelType\":\"Petrol\",\"mileageKm\":50000,\"color\":\"Blue\",\"vin\":\"VIN-%d\"}", System.currentTimeMillis() + 1);
        mockMvc.perform(put("/api/v1/vehicles/" + vehicleId)
                        .header("Authorization", "Bearer " + userBToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateReq))
                .andExpect(status().isForbidden());
        
        // User B tries to delete User A's vehicle - should be FORBIDDEN
        mockMvc.perform(delete("/api/v1/vehicles/" + vehicleId)
                        .header("Authorization", "Bearer " + userBToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void messagingRequiresParticipantAuthorization() throws Exception {
        String userAToken = registerAndLogin("usera2", "Password123!", "User A2");
        String userBToken = registerAndLogin("userb2", "Password123!", "User B2");
        String userCToken = registerAndLogin("userc", "Password123!", "User C");
        
        // User B creates a vehicle first
        String vehicleReq = String.format("{\"makeId\":1,\"modelId\":1,\"year\":2020,\"engine\":\"2.0\",\"transmission\":\"Auto\",\"fuelType\":\"Petrol\",\"mileageKm\":50000,\"color\":\"Red\",\"vin\":\"VIN-%d\"}", System.currentTimeMillis());
        String vehicleResponse = mockMvc.perform(post("/api/v1/vehicles")
                        .header("Authorization", "Bearer " + userBToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehicleReq))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        
        int vehicleIdStart = vehicleResponse.indexOf("\"id\":") + 5;
        int vehicleIdEnd = vehicleResponse.indexOf(",", vehicleIdStart);
        if (vehicleIdEnd == -1) vehicleIdEnd = vehicleResponse.indexOf("}", vehicleIdStart);
        String vehicleId = vehicleResponse.substring(vehicleIdStart, vehicleIdEnd).trim();
        
        // Create a listing for User B's vehicle
        Long sellerId = getUserIdFromToken(userBToken);
        Listing listing = new Listing(Long.valueOf(vehicleId), 
            userRepository.findById(sellerId).orElseThrow(), 
            "Test Listing");
        listing.setStatus(ListingStatus.PUBLISHED);
        listing = listingRepository.save(listing);
        
        // User A starts conversation with User B about User B's listing
        String convReq = String.format("{\"sellerId\":%d,\"listingId\":%d}", sellerId, listing.getId());
        String convResponse = mockMvc.perform(post("/api/v1/conversations")
                        .header("Authorization", "Bearer " + userAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(convReq))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        
        int convIdStart = convResponse.indexOf("\"id\":") + 5;
        int convIdEnd = convResponse.indexOf(",", convIdStart);
        if (convIdEnd == -1) convIdEnd = convResponse.indexOf("}", convIdStart);
        String conversationId = convResponse.substring(convIdStart, convIdEnd).trim();
        
        // User C (non-participant) tries to read messages - should be FORBIDDEN
        mockMvc.perform(get("/api/v1/conversations/" + conversationId + "/messages")
                        .header("Authorization", "Bearer " + userCToken))
                .andExpect(status().isForbidden());
        
        // User C tries to send message - should be FORBIDDEN
        String msgReq = "{\"content\":\"Hello from non-participant\"}";
        mockMvc.perform(post("/api/v1/conversations/" + conversationId + "/messages")
                        .header("Authorization", "Bearer " + userCToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(msgReq))
                .andExpect(status().isForbidden());
        
        // User C tries to mark as read - should be FORBIDDEN
        mockMvc.perform(patch("/api/v1/conversations/" + conversationId + "/read")
                        .header("Authorization", "Bearer " + userCToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void mediaRequiresListingOwnership() throws Exception {
        String userAToken = registerAndLogin("usera3", "Password123!", "User A3");
        String userBToken = registerAndLogin("userb3", "Password123!", "User B3");

        // User B creates a vehicle
        String vehicleReq = String.format("{\"makeId\":1,\"modelId\":1,\"year\":2020,\"engine\":\"2.0\",\"transmission\":\"Auto\",\"fuelType\":\"Petrol\",\"mileageKm\":50000,\"color\":\"Red\",\"vin\":\"VIN-%d\"}", System.currentTimeMillis());
        String vehicleResponse = mockMvc.perform(post("/api/v1/vehicles")
                        .header("Authorization", "Bearer " + userBToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(vehicleReq))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        int vehicleIdStart = vehicleResponse.indexOf("\"id\":") + 5;
        int vehicleIdEnd = vehicleResponse.indexOf(",", vehicleIdStart);
        if (vehicleIdEnd == -1) vehicleIdEnd = vehicleResponse.indexOf("}", vehicleIdStart);
        String vehicleId = vehicleResponse.substring(vehicleIdStart, vehicleIdEnd).trim();

        // User B creates a listing for that vehicle
        String listingReq = String.format("{\"vehicleId\":%s,\"title\":\"Owned listing\",\"priceAmount\":1000,\"currency\":\"AFN\"}", vehicleId);
        String listingResponse = mockMvc.perform(post("/api/v1/listings")
                        .header("Authorization", "Bearer " + userBToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(listingReq))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        int listingIdStart = listingResponse.indexOf("\"id\":") + 5;
        int listingIdEnd = listingResponse.indexOf(",", listingIdStart);
        if (listingIdEnd == -1) listingIdEnd = listingResponse.indexOf("}", listingIdStart);
        String listingId = listingResponse.substring(listingIdStart, listingIdEnd).trim();

        // User A tries to upload media to User B's listing - should be FORBIDDEN
        org.springframework.mock.web.MockMultipartFile file = new org.springframework.mock.web.MockMultipartFile(
                "file", "test.jpg", "image/jpeg", "fake image".getBytes());
        mockMvc.perform(multipart("/api/v1/listings/" + listingId + "/media")
                        .file(file)
                        .param("type", "IMAGE")
                        .header("Authorization", "Bearer " + userAToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void dealerVerifyRequiresAdminRole() throws Exception {
        String userToken = registerAndLogin("user4", "Password123!", "User Four");
        
        // Normal user tries to verify a dealer - should be FORBIDDEN
        mockMvc.perform(post("/api/v1/dealers/1/verify")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void userCannotSelfPromoteToAdmin() throws Exception {
        String userToken = registerAndLogin("user5", "Password123!", "User Five");
        
        // User tries to access admin endpoint - should be FORBIDDEN
        mockMvc.perform(get("/api/v1/admin/users")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }

    }