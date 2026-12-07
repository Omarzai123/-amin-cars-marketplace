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
class FavoriteApiIntegrationTest {

    private static final String PASSWORD = "Password123!";

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private String registerAndToken(String email) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("email", email);
        body.put("password", PASSWORD);
        body.put("fullName", "Fav User");
        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("accessToken").asText();
    }

    private long createListing(String token, String title) throws Exception {
        MvcResult makesResult = mockMvc.perform(get("/api/v1/public/vehicle-catalog/makes"))
                .andExpect(status().isOk())
                .andReturn();
        long makeId = objectMapper.readTree(makesResult.getResponse().getContentAsString()).get(0).get("id").asLong();

        MvcResult modelsResult = mockMvc.perform(get("/api/v1/public/vehicle-catalog/makes/{makeId}/models", makeId))
                .andExpect(status().isOk())
                .andReturn();
        long modelId = objectMapper.readTree(modelsResult.getResponse().getContentAsString()).get(0).get("id").asLong();

        Map<String, Object> vehicle = new LinkedHashMap<>();
        vehicle.put("makeId", makeId);
        vehicle.put("modelId", modelId);
        vehicle.put("year", 2021);
        vehicle.put("engine", "2.0L");
        vehicle.put("transmission", "AUTOMATIC");
        vehicle.put("fuelType", "PETROL");
        vehicle.put("mileageKm", 10000);
        vehicle.put("color", "Black");
        MvcResult vehicleResult = mockMvc.perform(post("/api/v1/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vehicle)))
                .andExpect(status().isOk())
                .andReturn();
        long vehicleId = objectMapper.readTree(vehicleResult.getResponse().getContentAsString()).get("id").asLong();

        Map<String, Object> listing = new LinkedHashMap<>();
        listing.put("vehicleId", vehicleId);
        listing.put("title", title);
        listing.put("priceAmount", 20000);
        listing.put("currency", "AFN");
        MvcResult listingResult = mockMvc.perform(post("/api/v1/listings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(listing)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(listingResult.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    void addListAndRemoveFavorite() throws Exception {
        String token = registerAndToken("fav" + System.nanoTime() + "@example.com");
        long listingId = createListing(token, "Fav target");

        mockMvc.perform(post("/api/v1/favorites/{listingId}", listingId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.listingId").value((int) listingId));

        mockMvc.perform(get("/api/v1/favorites")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].listingId").value((int) listingId));

        mockMvc.perform(get("/api/v1/favorites/{listingId}/status", listingId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(true));

        mockMvc.perform(delete("/api/v1/favorites/{listingId}", listingId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/favorites/{listingId}/status", listingId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(false));
    }

    @Test
    void duplicateFavorite_returns409() throws Exception {
        String token = registerAndToken("favdup" + System.nanoTime() + "@example.com");
        long listingId = createListing(token, "Dup target");

        mockMvc.perform(post("/api/v1/favorites/{listingId}", listingId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/favorites/{listingId}", listingId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errorCode").value("ALREADY_FAVORITED"));
    }

    @Test
    void favoriteNonexistentListing_returns404() throws Exception {
        String token = registerAndToken("fav404" + System.nanoTime() + "@example.com");
        mockMvc.perform(post("/api/v1/favorites/{listingId}", 999999L)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("LISTING_NOT_FOUND"));
    }

    @Test
    void favoritesRequireAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/favorites"))
                .andExpect(status().isForbidden());
    }

    @Test
    void favoritesAreScopedToOwner() throws Exception {
        String ownerToken = registerAndToken("favown" + System.nanoTime() + "@example.com");
        long listingId = createListing(ownerToken, "Owned target");
        mockMvc.perform(post("/api/v1/favorites/{listingId}", listingId)
                        .header("Authorization", "Bearer " + ownerToken))
                .andExpect(status().isOk());

        String otherToken = registerAndToken("favother" + System.nanoTime() + "@example.com");
        mockMvc.perform(get("/api/v1/favorites")
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(0));
    }
}