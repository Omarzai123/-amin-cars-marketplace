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
class VehicleApiIntegrationTest {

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

    @Test
    void getNonexistentVehicle_returns404() throws Exception {
        String token = registerAndToken("veh404" + System.nanoTime() + "@example.com");
        mockMvc.perform(get("/api/v1/vehicles/{id}", 999999L)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("VEHICLE_NOT_FOUND"));
    }

    @Test
    void getDeletedVehicle_returns404() throws Exception {
        String token = registerAndToken("vehdel" + System.nanoTime() + "@example.com");
        long makeId = firstMakeId();
        long modelId = firstModelId(makeId);
        long id = createVehicle(token, makeId, modelId);

        mockMvc.perform(delete("/api/v1/vehicles/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/vehicles/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("VEHICLE_NOT_FOUND"));
    }

    @Test
    void updateAndDeleteByNonOwner_return403() throws Exception {
        String token = registerAndToken("vehown" + System.nanoTime() + "@example.com");
        long makeId = firstMakeId();
        long modelId = firstModelId(makeId);
        long id = createVehicle(token, makeId, modelId);

        String otherToken = registerAndToken("vehother" + System.nanoTime() + "@example.com");
        Map<String, Object> update = new LinkedHashMap<>();
        update.put("makeId", makeId);
        update.put("modelId", modelId);
        update.put("year", 2021);
        update.put("engine", "3.0L");
        update.put("transmission", "AUTOMATIC");
        update.put("fuelType", "PETROL");
        update.put("mileageKm", 5000);
        update.put("color", "Black");

        mockMvc.perform(put("/api/v1/vehicles/{id}", id)
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/v1/vehicles/{id}", id)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void listVehicles_requiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/vehicles"))
                .andExpect(status().isForbidden());
    }
}