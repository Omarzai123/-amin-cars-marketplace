package com.amincars;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class VehicleCatalogApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void listMakes_isPublicAndReturnsSeededData() throws Exception {
        mockMvc.perform(get("/api/v1/public/vehicle-catalog/makes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").isNumber())
                .andExpect(jsonPath("$[0].nameEn").isNotEmpty());
    }

    @Test
    void listModelsByMake_returnsModelsForExistingMake() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/public/vehicle-catalog/makes"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode makes = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(makes.isArray()).isTrue();
        assertThat(makes.size()).isGreaterThan(0);

        long makeId = makes.get(0).get("id").asLong();
        mockMvc.perform(get("/api/v1/public/vehicle-catalog/makes/{makeId}/models", makeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].makeId").value((int) makeId))
                .andExpect(jsonPath("$[0].nameEn").isNotEmpty());
    }

    @Test
    void listModelsByMake_withInvalidId_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/public/vehicle-catalog/makes/{makeId}/models", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("MAKE_NOT_FOUND"));
    }

    @Test
    void listModelsByMake_withNonPositiveId_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/public/vehicle-catalog/makes/{makeId}/models", 0))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("MAKE_NOT_FOUND"));
    }
}