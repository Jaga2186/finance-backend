package com.finance.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finance.backend.dto.request.LoginRequest;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String getToken(String email, String password) throws Exception {
        LoginRequest loginRequest = LoginRequest.builder()
                .email(email).password(password).build();

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        return objectMapper.readTree(responseBody).get("data").get("token").asText();
    }

    @Test
    @Order(1)
    @DisplayName("GET /api/dashboard/summary - Analyst can access")
    void getSummary_asAnalyst_shouldReturnOk() throws Exception {
        String token = getToken("analyst@finance.com", "analyst123");

        mockMvc.perform(get("/api/dashboard/summary")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalIncome").exists())
                .andExpect(jsonPath("$.data.totalExpenses").exists())
                .andExpect(jsonPath("$.data.netBalance").exists())
                .andExpect(jsonPath("$.data.totalRecords").exists())
                .andExpect(jsonPath("$.data.categoryTotals").isArray())
                .andExpect(jsonPath("$.data.recentActivity").isArray());
    }

    @Test
    @Order(2)
    @DisplayName("GET /api/dashboard/summary - Viewer cannot access summary")
    void getSummary_asViewer_shouldReturnForbidden() throws Exception {
        String token = getToken("viewer@finance.com", "viewer123");

        mockMvc.perform(get("/api/dashboard/summary")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(3)
    @DisplayName("GET /api/dashboard/category-totals - Admin can access")
    void getCategoryTotals_asAdmin_shouldReturnOk() throws Exception {
        String token = getToken("admin@finance.com", "admin123");

        mockMvc.perform(get("/api/dashboard/category-totals")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @Order(4)
    @DisplayName("GET /api/dashboard/trends - Returns monthly trends")
    void getMonthlyTrends_shouldReturnOk() throws Exception {
        String token = getToken("analyst@finance.com", "analyst123");

        mockMvc.perform(get("/api/dashboard/trends")
                        .header("Authorization", "Bearer " + token)
                        .param("months", "6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @Order(5)
    @DisplayName("GET /api/dashboard/recent - All roles can access")
    void getRecentActivity_asViewer_shouldReturnOk() throws Exception {
        String token = getToken("viewer@finance.com", "viewer123");

        mockMvc.perform(get("/api/dashboard/recent")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    @Order(6)
    @DisplayName("GET /api/dashboard/trends - Viewer cannot access trends")
    void getTrends_asViewer_shouldReturnForbidden() throws Exception {
        String token = getToken("viewer@finance.com", "viewer123");

        mockMvc.perform(get("/api/dashboard/trends")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }
}
