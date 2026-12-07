package com.amincars;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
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
class ListingMediaApiIntegrationTest {

    private static final String PASSWORD = "Password123!";
    private static final byte[] PNG = new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};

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
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("accessToken").asText();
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

    private long createVehicle(String token) throws Exception {
        long makeId = firstMakeId();
        long modelId = firstModelId(makeId);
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

    private long createListing(String token) throws Exception {
        long vehicleId = createVehicle(token);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("vehicleId", vehicleId);
        body.put("title", "Media car");
        body.put("priceAmount", 20000);
        body.put("currency", "AFN");
        MvcResult result = mockMvc.perform(post("/api/v1/listings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    private MockMultipartFile image(String name) {
        return new MockMultipartFile("file", name, "image/png", PNG);
    }

    @Test
    void uploadThenList_returnsCoverMedia() throws Exception {
        String token = registerAndToken("media1" + System.nanoTime() + "@example.com");
        long listingId = createListing(token);

        mockMvc.perform(multipart("/api/v1/listings/{listingId}/media", listingId)
                        .file(image("a.png"))
                        .param("type", "IMAGE")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cover").value(true))
                .andExpect(jsonPath("$.mediaType").value("IMAGE"));

        mockMvc.perform(get("/api/v1/listings/{listingId}/media", listingId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void uploadInvalidType_returns422() throws Exception {
        String token = registerAndToken("media2" + System.nanoTime() + "@example.com");
        long listingId = createListing(token);

        MockMultipartFile text = new MockMultipartFile("file", "a.txt", "text/plain", "hello".getBytes());
        mockMvc.perform(multipart("/api/v1/listings/{listingId}/media", listingId)
                        .file(text)
                        .param("type", "IMAGE")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errorCode").value("INVALID_FILE_TYPE"));
    }

    @Test
    void uploadWithoutAuth_returns403() throws Exception {
        String token = registerAndToken("media3" + System.nanoTime() + "@example.com");
        long listingId = createListing(token);

        mockMvc.perform(multipart("/api/v1/listings/{listingId}/media", listingId)
                        .file(image("a.png"))
                        .param("type", "IMAGE"))
                .andExpect(status().isForbidden());
    }

    @Test
    void uploadToNonexistentListing_returns404() throws Exception {
        String token = registerAndToken("media4" + System.nanoTime() + "@example.com");
        mockMvc.perform(multipart("/api/v1/listings/{listingId}/media", 999999L)
                        .file(image("a.png"))
                        .param("type", "IMAGE")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("LISTING_NOT_FOUND"));
    }

    @Test
    void uploadToOtherUsersListing_returns403() throws Exception {
        String owner = registerAndToken("media5" + System.nanoTime() + "@example.com");
        long listingId = createListing(owner);
        String other = registerAndToken("media6" + System.nanoTime() + "@example.com");

        mockMvc.perform(multipart("/api/v1/listings/{listingId}/media", listingId)
                        .file(image("a.png"))
                        .param("type", "IMAGE")
                        .header("Authorization", "Bearer " + other))
                .andExpect(status().isForbidden());
    }

    @Test
    void setPrimaryAndDeletePrimary_promotesRemaining() throws Exception {
        String token = registerAndToken("media7" + System.nanoTime() + "@example.com");
        long listingId = createListing(token);

        MvcResult first = mockMvc.perform(multipart("/api/v1/listings/{listingId}/media", listingId)
                        .file(image("a.png"))
                        .param("type", "IMAGE")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        long firstId = objectMapper.readTree(first.getResponse().getContentAsString()).get("id").asLong();

        MvcResult second = mockMvc.perform(multipart("/api/v1/listings/{listingId}/media", listingId)
                        .file(image("b.png"))
                        .param("type", "IMAGE")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cover").value(false))
                .andReturn();
        long secondId = objectMapper.readTree(second.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(patch("/api/v1/listings/{listingId}/media/{mediaId}/primary", listingId, secondId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cover").value(true));

        mockMvc.perform(delete("/api/v1/listings/{listingId}/media/{mediaId}", listingId, secondId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/listings/{listingId}/media", listingId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value((int) firstId))
                .andExpect(jsonPath("$[0].cover").value(true));
    }

    @Test
    void listingView_includesImagesAndPrimary() throws Exception {
        String token = registerAndToken("media8" + System.nanoTime() + "@example.com");
        long listingId = createListing(token);

        mockMvc.perform(multipart("/api/v1/listings/{listingId}/media", listingId)
                        .file(image("a.png"))
                        .param("type", "IMAGE")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/listings/{listingId}/status", listingId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PUBLISHED\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/listings/{id}", listingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.images.length()").value(1))
                .andExpect(jsonPath("$.primaryImage").isNotEmpty())
                .andExpect(jsonPath("$.primaryImage.mediaType").value("IMAGE"));
    }
}