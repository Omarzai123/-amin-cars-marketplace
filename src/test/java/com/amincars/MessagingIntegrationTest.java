package com.amincars;

import com.amincars.repository.UserAccountRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class MessagingIntegrationTest {

    private static final String PASSWORD = "Password123!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserAccountRepository userRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private String registerAndToken(String email) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("email", email);
        body.put("password", PASSWORD);
        body.put("fullName", "Test User");
        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("accessToken").asText();
    }

    private long firstMakeId() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/public/vehicle-catalog/makes"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode makes = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(makes.size()).isGreaterThan(0);
        return makes.get(0).get("id").asLong();
    }

    private long firstModelId(long makeId) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/public/vehicle-catalog/makes/{makeId}/models", makeId))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode models = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(models.size()).isGreaterThan(0);
        return models.get(0).get("id").asLong();
    }

    private long createVehicle(String token, long makeId, long modelId) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("makeId", makeId);
        body.put("modelId", modelId);
        body.put("year", 2020);
        body.put("engine", "2.0L");
        body.put("transmission", "AUTOMATIC");
        body.put("fuelType", "PETROL");
        body.put("mileageKm", 15000);
        body.put("color", "White");
        body.put("vin", "VIN" + System.nanoTime());
        MvcResult result = mockMvc.perform(post("/api/v1/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private long createListing(String token, long vehicleId, String title) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("vehicleId", vehicleId);
        body.put("title", title);
        body.put("priceAmount", 10000);
        body.put("currency", "AFN");
        MvcResult result = mockMvc.perform(post("/api/v1/listings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private void publishListing(String token, long listingId) throws Exception {
        mockMvc.perform(patch("/api/v1/listings/{id}/status", listingId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PUBLISHED\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void fullConversationFlow_startSendListRead() throws Exception {
        // Buyer and seller setup
        String buyerToken = registerAndToken("buyer" + System.nanoTime() + "@example.com");
        String sellerToken = registerAndToken("seller" + System.nanoTime() + "@example.com");

        // Seller creates vehicle and listing
        long makeId = firstMakeId();
        long modelId = firstModelId(makeId);
        long vehicleId = createVehicle(sellerToken, makeId, modelId);
        long listingId = createListing(sellerToken, vehicleId, "Test Car for Sale");
        publishListing(sellerToken, listingId);

        // Buyer starts conversation with seller about the listing
        Map<String, Object> startConv = new LinkedHashMap<>();
        startConv.put("sellerId", getUserIdFromToken(sellerToken));
        startConv.put("listingId", listingId);
        MvcResult convResult = mockMvc.perform(post("/api/v1/conversations")
                        .header("Authorization", "Bearer " + buyerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(startConv)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode convJson = objectMapper.readTree(convResult.getResponse().getContentAsString());
        long conversationId = convJson.get("id").asLong();

        // Buyer sends first message
        Map<String, Object> msg1 = new LinkedHashMap<>();
        msg1.put("content", "Hi, is this car still available?");
        MvcResult msgResult1 = mockMvc.perform(post("/api/v1/conversations/{id}/messages", conversationId)
                        .header("Authorization", "Bearer " + buyerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(msg1)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode msgJson1 = objectMapper.readTree(msgResult1.getResponse().getContentAsString());
        assertThat(msgJson1.get("content").asText()).isEqualTo("Hi, is this car still available?");
        assertThat(msgJson1.get("senderId").asLong()).isEqualTo(getUserIdFromToken(buyerToken));
        assertThat(msgJson1.get("readAt").isNull()).isTrue();

        // Seller sends reply
        Map<String, Object> msg2 = new LinkedHashMap<>();
        msg2.put("content", "Yes, it's available!");
        MvcResult msgResult2 = mockMvc.perform(post("/api/v1/conversations/{id}/messages", conversationId)
                        .header("Authorization", "Bearer " + sellerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(msg2)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode msgJson2 = objectMapper.readTree(msgResult2.getResponse().getContentAsString());
        assertThat(msgJson2.get("content").asText()).isEqualTo("Yes, it's available!");
        assertThat(msgJson2.get("senderId").asLong()).isEqualTo(getUserIdFromToken(sellerToken));

        // Buyer lists messages - should see both
        MvcResult listResult = mockMvc.perform(get("/api/v1/conversations/{id}/messages", conversationId)
                        .header("Authorization", "Bearer " + buyerToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode messagesJson = objectMapper.readTree(listResult.getResponse().getContentAsString());
        JsonNode content = messagesJson.get("content");
        assertThat(content.size()).isEqualTo(2);
        assertThat(content.get(0).get("content").asText()).isEqualTo("Hi, is this car still available?");
        assertThat(content.get(1).get("content").asText()).isEqualTo("Yes, it's available!");

        // Seller marks messages as read
        mockMvc.perform(patch("/api/v1/conversations/{id}/read", conversationId)
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isNoContent());

        // Seller lists messages - both should now be marked read
        MvcResult listResult2 = mockMvc.perform(get("/api/v1/conversations/{id}/messages", conversationId)
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode messagesJson2 = objectMapper.readTree(listResult2.getResponse().getContentAsString());
        JsonNode content2 = messagesJson2.get("content");
        assertThat(content2.get(0).get("readAt")).isNotNull();
        assertThat(content2.get(1).get("readAt")).isNotNull();

        // Both users can list their conversations
        MvcResult convListBuyer = mockMvc.perform(get("/api/v1/conversations")
                        .header("Authorization", "Bearer " + buyerToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode buyerConvs = objectMapper.readTree(convListBuyer.getResponse().getContentAsString()).get("content");
        assertThat(buyerConvs.size()).isEqualTo(1);

        MvcResult convListSeller = mockMvc.perform(get("/api/v1/conversations")
                        .header("Authorization", "Bearer " + sellerToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode sellerConvs = objectMapper.readTree(convListSeller.getResponse().getContentAsString()).get("content");
        assertThat(sellerConvs.size()).isEqualTo(1);
    }

    @Test
    void sendMessage_withEmptyContent_returns400() throws Exception {
        String buyerToken = registerAndToken("buyer2" + System.nanoTime() + "@example.com");
        String sellerToken = registerAndToken("seller2" + System.nanoTime() + "@example.com");

        long makeId = firstMakeId();
        long modelId = firstModelId(makeId);
        long vehicleId = createVehicle(sellerToken, makeId, modelId);
        long listingId = createListing(sellerToken, vehicleId, "Test Car");
        publishListing(sellerToken, listingId);

        Map<String, Object> startConv = new LinkedHashMap<>();
        startConv.put("sellerId", getUserIdFromToken(sellerToken));
        startConv.put("listingId", listingId);
        MvcResult convResult = mockMvc.perform(post("/api/v1/conversations")
                        .header("Authorization", "Bearer " + buyerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(startConv)))
                .andExpect(status().isOk())
                .andReturn();
        long conversationId = objectMapper.readTree(convResult.getResponse().getContentAsString()).get("id").asLong();

        // Try to send empty message
        Map<String, Object> emptyMsg = new LinkedHashMap<>();
        emptyMsg.put("content", "");
        mockMvc.perform(post("/api/v1/conversations/{id}/messages", conversationId)
                        .header("Authorization", "Bearer " + buyerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emptyMsg)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("VALIDATION_ERROR"));
    }

    @Test
    void sendMessage_toNonexistentConversation_returns404() throws Exception {
        String buyerToken = registerAndToken("buyer3" + System.nanoTime() + "@example.com");

        Map<String, Object> msg = new LinkedHashMap<>();
        msg.put("content", "Hello");
        mockMvc.perform(post("/api/v1/conversations/{id}/messages", 999999L)
                        .header("Authorization", "Bearer " + buyerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(msg)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("CONVERSATION_NOT_FOUND"));
    }

    @Test
    void listMessages_nonexistentConversation_returns404() throws Exception {
        String buyerToken = registerAndToken("buyer4" + System.nanoTime() + "@example.com");

        mockMvc.perform(get("/api/v1/conversations/{id}/messages", 999999L)
                        .header("Authorization", "Bearer " + buyerToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("CONVERSATION_NOT_FOUND"));
    }

    @Test
    void markRead_nonexistentConversation_returns404() throws Exception {
        String buyerToken = registerAndToken("buyer5" + System.nanoTime() + "@example.com");

        mockMvc.perform(patch("/api/v1/conversations/{id}/read", 999999L)
                        .header("Authorization", "Bearer " + buyerToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("CONVERSATION_NOT_FOUND"));
    }

    @Test
    void conversationParticipantCanAccess_butOthersCannot() throws Exception {
        String buyerToken = registerAndToken("buyer6" + System.nanoTime() + "@example.com");
        String sellerToken = registerAndToken("seller6" + System.nanoTime() + "@example.com");
        String outsiderToken = registerAndToken("outsider" + System.nanoTime() + "@example.com");

        long makeId = firstMakeId();
        long modelId = firstModelId(makeId);
        long vehicleId = createVehicle(sellerToken, makeId, modelId);
        long listingId = createListing(sellerToken, vehicleId, "Test Car");
        publishListing(sellerToken, listingId);

        Map<String, Object> startConv = new LinkedHashMap<>();
        startConv.put("sellerId", getUserIdFromToken(sellerToken));
        startConv.put("listingId", listingId);
        MvcResult convResult = mockMvc.perform(post("/api/v1/conversations")
                        .header("Authorization", "Bearer " + buyerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(startConv)))
                .andExpect(status().isOk())
                .andReturn();
        long conversationId = objectMapper.readTree(convResult.getResponse().getContentAsString()).get("id").asLong();

        // Outsider cannot list messages
        mockMvc.perform(get("/api/v1/conversations/{id}/messages", conversationId)
                        .header("Authorization", "Bearer " + outsiderToken))
                .andExpect(status().isForbidden());

        // Outsider cannot send message
        Map<String, Object> msg = new LinkedHashMap<>();
        msg.put("content", "Hack attempt");
        mockMvc.perform(post("/api/v1/conversations/{id}/messages", conversationId)
                        .header("Authorization", "Bearer " + outsiderToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(msg)))
                .andExpect(status().isForbidden());

        // Outsider cannot mark as read
        mockMvc.perform(patch("/api/v1/conversations/{id}/read", conversationId)
                        .header("Authorization", "Bearer " + outsiderToken))
                .andExpect(status().isForbidden());

        // But participants can
        mockMvc.perform(get("/api/v1/conversations/{id}/messages", conversationId)
                        .header("Authorization", "Bearer " + buyerToken))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/conversations/{id}/messages", conversationId)
                        .header("Authorization", "Bearer " + sellerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("content", "Reply"))))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/conversations/{id}/read", conversationId)
                        .header("Authorization", "Bearer " + buyerToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void unauthenticatedRequests_return403() throws Exception {
        mockMvc.perform(get("/api/v1/conversations"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/conversations/1/messages"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/conversations/1/messages")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"test\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/v1/conversations/1/read"))
                .andExpect(status().isForbidden());
    }

    @Transactional
    private long getUserIdFromToken(String token) throws Exception {
        String[] parts = token.split("\\.");
        String payload = new String(java.util.Base64.getUrlDecoder().decode(parts[1]));
        int emailStart = payload.indexOf("\"sub\":\"") + 7;
        int emailEnd = payload.indexOf("\"", emailStart);
        String email = payload.substring(emailStart, emailEnd);
        return userRepository.findByEmail(email).orElseThrow().getId();
    }
}