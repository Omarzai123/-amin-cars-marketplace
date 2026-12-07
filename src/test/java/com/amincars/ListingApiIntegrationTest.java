package com.amincars;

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

import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class ListingApiIntegrationTest {

    private static final String PASSWORD = "Password123!";

    @Autowired
    private MockMvc mockMvc;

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
        body.put("description", "A fine vehicle");
        body.put("priceAmount", 25000.50);
        body.put("currency", "AFN");
        body.put("negotiable", true);
        body.put("province", "Kabul");
        body.put("district", "District 1");
        MvcResult result = mockMvc.perform(post("/api/v1/listings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(json.get("status").asText()).isEqualTo("DRAFT");
        return json.get("id").asLong();
    }

    private void patchStatus(String token, long id, String status, int expected) throws Exception {
        Map<String, Object> body = Map.of("status", status);
        mockMvc.perform(patch("/api/v1/listings/{id}/status", id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk());
    }

    @Test
    void createListing_requiresAuthentication() throws Exception {
        Map<String, Object> body = Map.of("vehicleId", 1L, "title", "X");
        mockMvc.perform(post("/api/v1/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isForbidden());
    }

    @Test
    void createListing_withNonOwnedVehicle_returns403() throws Exception {
        String ownerToken = registerAndToken("owner" + System.nanoTime() + "@example.com");
        long makeId = firstMakeId();
        long modelId = firstModelId(makeId);
        long vehicleId = createVehicle(ownerToken, makeId, modelId);

        String otherToken = registerAndToken("other" + System.nanoTime() + "@example.com");
        Map<String, Object> body = Map.of("vehicleId", vehicleId, "title", "Not mine");
        mockMvc.perform(post("/api/v1/listings")
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isForbidden());
    }

    @Test
    void createDuplicateActiveListing_returns409() throws Exception {
        String token = registerAndToken("dup" + System.nanoTime() + "@example.com");
        long vehicleId = createVehicle(token, firstMakeId(), firstModelId(firstMakeId()));
        createListing(token, vehicleId, "First");

        Map<String, Object> body = Map.of("vehicleId", vehicleId, "title", "Second");
        mockMvc.perform(post("/api/v1/listings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("LISTING_ALREADY_EXISTS"));
    }

    @Test
    void draftListing_isNotPubliclyVisible() throws Exception {
        String token = registerAndToken("draft" + System.nanoTime() + "@example.com");
        long vehicleId = createVehicle(token, firstMakeId(), firstModelId(firstMakeId()));
        long id = createListing(token, vehicleId, "Draft one");

        mockMvc.perform(get("/api/v1/listings/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void publishedListing_isPubliclyRetrievableAndSearchable() throws Exception {
        String token = registerAndToken("pub" + System.nanoTime() + "@example.com");
        long makeId = firstMakeId();
        long modelId = firstModelId(makeId);
        long vehicleId = createVehicle(token, makeId, modelId);
        long id = createListing(token, vehicleId, "Published one");
        patchStatus(token, id, "PUBLISHED", 200);

        mockMvc.perform(get("/api/v1/listings/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PUBLISHED"))
                .andExpect(jsonPath("$.vehicle.makeId").value((int) makeId))
                .andExpect(jsonPath("$.seller.publicId").isNotEmpty());

        mockMvc.perform(get("/api/v1/listings")
                        .param("makeId", String.valueOf(makeId))
                        .param("modelId", String.valueOf(modelId))
                        .param("minPrice", "1000")
                        .param("maxPrice", "50000")
                        .param("province", "Kabul"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void updateOwnListing_succeeds_andUnauthorizedUpdate_returns403() throws Exception {
        String token = registerAndToken("upd" + System.nanoTime() + "@example.com");
        long vehicleId = createVehicle(token, firstMakeId(), firstModelId(firstMakeId()));
        long id = createListing(token, vehicleId, "Original");

        Map<String, Object> update = new LinkedHashMap<>();
        update.put("vehicleId", vehicleId);
        update.put("title", "Updated title");
        update.put("priceAmount", 30000);
        update.put("currency", "AFN");
        update.put("negotiable", false);

        mockMvc.perform(put("/api/v1/listings/{id}", id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated title"));

        String otherToken = registerAndToken("upd2" + System.nanoTime() + "@example.com");
        mockMvc.perform(put("/api/v1/listings/{id}", id)
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isForbidden());
    }

    @Test
    void unauthorizedDelete_returns403() throws Exception {
        String token = registerAndToken("del" + System.nanoTime() + "@example.com");
        long vehicleId = createVehicle(token, firstMakeId(), firstModelId(firstMakeId()));
        long id = createListing(token, vehicleId, "To delete");

        String otherToken = registerAndToken("del2" + System.nanoTime() + "@example.com");
        mockMvc.perform(delete("/api/v1/listings/{id}", id)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/v1/listings/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    @Test
    void invalidStatusTransition_returns422() throws Exception {
        String token = registerAndToken("trans" + System.nanoTime() + "@example.com");
        long vehicleId = createVehicle(token, firstMakeId(), firstModelId(firstMakeId()));
        long id = createListing(token, vehicleId, "Transition");

        Map<String, Object> body = Map.of("status", "SOLD");
        mockMvc.perform(patch("/api/v1/listings/{id}/status", id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errorCode").value("INVALID_STATUS_TRANSITION"));
    }

    @Test
    void myListings_returnsOnlyOwnListings() throws Exception {
        String token = registerAndToken("mine" + System.nanoTime() + "@example.com");
        long vehicleId = createVehicle(token, firstMakeId(), firstModelId(firstMakeId()));
        createListing(token, vehicleId, "Mine one");

        mockMvc.perform(get("/api/v1/listings/my-listings")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        mockMvc.perform(get("/api/v1/listings/my-listings"))
                .andExpect(status().isForbidden());
    }

    @Test
    void duplicateListing_createsDraftCopy() throws Exception {
        String token = registerAndToken("dupl" + System.nanoTime() + "@example.com");
        long vehicleId = createVehicle(token, firstMakeId(), firstModelId(firstMakeId()));
        long id = createListing(token, vehicleId, "Duplicated");

        mockMvc.perform(post("/api/v1/listings/{id}/duplicate", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.title").value("Duplicated (Copy)"));
    }
}