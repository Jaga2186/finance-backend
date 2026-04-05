package com.finance.backend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finance.backend.dto.request.CreateRecordRequest;
import com.finance.backend.dto.request.LoginRequest;
import com.finance.backend.entity.enums.Category;
import com.finance.backend.entity.enums.RecordType;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RecordControllerTest {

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
    @DisplayName("POST /api/records - Admin can create records")
    void createRecord_asAdmin_shouldReturnCreated() throws Exception {
        String token = getToken("admin@finance.com", "admin123");

        CreateRecordRequest request = CreateRecordRequest.builder()
                .amount(new BigDecimal("1500.00"))
                .type(RecordType.INCOME)
                .category(Category.SALARY)
                .date(LocalDate.now())
                .description("Test salary payment")
                .build();

        mockMvc.perform(post("/api/records")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.amount").value(1500.00))
                .andExpect(jsonPath("$.data.type").value("INCOME"))
                .andExpect(jsonPath("$.data.category").value("SALARY"));
    }

    @Test
    @Order(2)
    @DisplayName("POST /api/records - Viewer cannot create records")
    void createRecord_asViewer_shouldReturnForbidden() throws Exception {
        String token = getToken("viewer@finance.com", "viewer123");

        CreateRecordRequest request = CreateRecordRequest.builder()
                .amount(new BigDecimal("100.00"))
                .type(RecordType.EXPENSE)
                .category(Category.FOOD)
                .date(LocalDate.now())
                .build();

        mockMvc.perform(post("/api/records")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(3)
    @DisplayName("GET /api/records - All roles can view records")
    void getRecords_asViewer_shouldReturnOk() throws Exception {
        String token = getToken("viewer@finance.com", "viewer123");

        mockMvc.perform(get("/api/records")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content").isArray());
    }

    @Test
    @Order(4)
    @DisplayName("GET /api/records - Filtering by type")
    void getRecords_filterByType_shouldReturnFiltered() throws Exception {
        String token = getToken("admin@finance.com", "admin123");

        mockMvc.perform(get("/api/records")
                        .header("Authorization", "Bearer " + token)
                        .param("type", "INCOME"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @Order(5)
    @DisplayName("GET /api/records - Pagination")
    void getRecords_withPagination_shouldReturnPaginated() throws Exception {
        String token = getToken("admin@finance.com", "admin123");

        mockMvc.perform(get("/api/records")
                        .header("Authorization", "Bearer " + token)
                        .param("page", "0")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(5));
    }

    @Test
    @Order(6)
    @DisplayName("DELETE /api/records/{id} - Viewer cannot delete")
    void deleteRecord_asViewer_shouldReturnForbidden() throws Exception {
        String token = getToken("viewer@finance.com", "viewer123");

        mockMvc.perform(delete("/api/records/1")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(7)
    @DisplayName("POST /api/records - Validation: negative amount")
    void createRecord_negativeAmount_shouldReturnBadRequest() throws Exception {
        String token = getToken("admin@finance.com", "admin123");

        CreateRecordRequest request = CreateRecordRequest.builder()
                .amount(new BigDecimal("-100.00"))
                .type(RecordType.EXPENSE)
                .category(Category.FOOD)
                .date(LocalDate.now())
                .build();

        mockMvc.perform(post("/api/records")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(8)
    @DisplayName("GET /api/records - Unauthenticated request")
    void getRecords_noAuth_shouldReturnUnauthorized() throws Exception {
        mockMvc.perform(get("/api/records"))
                .andExpect(status().isUnauthorized());
    }
}
