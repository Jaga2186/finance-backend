package com.finance.backend.service;

import com.finance.backend.dto.request.CreateRecordRequest;
import com.finance.backend.dto.request.UpdateRecordRequest;
import com.finance.backend.dto.response.PaginatedResponse;
import com.finance.backend.dto.response.RecordResponse;
import com.finance.backend.entity.enums.Category;
import com.finance.backend.entity.enums.RecordType;
import com.finance.backend.exception.ResourceNotFoundException;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class FinancialRecordServiceTest {

    @Autowired
    private FinancialRecordService recordService;

    @Test
    @Order(1)
    @DisplayName("Create a financial record")
    void createRecord_shouldReturnCreated() {
        CreateRecordRequest request = CreateRecordRequest.builder()
                .amount(new BigDecimal("2500.00"))
                .type(RecordType.INCOME)
                .category(Category.SALARY)
                .date(LocalDate.now())
                .description("Monthly salary")
                .build();

        RecordResponse response = recordService.createRecord(request, "admin@finance.com");

        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals(new BigDecimal("2500.00"), response.getAmount());
        assertEquals(RecordType.INCOME, response.getType());
        assertEquals(Category.SALARY, response.getCategory());
        assertEquals("Monthly salary", response.getDescription());
    }

    @Test
    @Order(2)
    @DisplayName("Get records with pagination")
    void getRecords_shouldReturnPaginated() {
        PaginatedResponse<RecordResponse> response = recordService.getRecords(
                null, null, null, null, null, 0, 5);

        assertNotNull(response);
        assertNotNull(response.getContent());
        assertTrue(response.getSize() <= 5);
    }

    @Test
    @Order(3)
    @DisplayName("Get records filtered by type")
    void getRecords_filterByType_shouldReturnFiltered() {
        PaginatedResponse<RecordResponse> response = recordService.getRecords(
                RecordType.INCOME, null, null, null, null, 0, 10);

        assertNotNull(response);
        response.getContent().forEach(record ->
                assertEquals(RecordType.INCOME, record.getType()));
    }

    @Test
    @Order(4)
    @DisplayName("Update a financial record")
    void updateRecord_shouldReturnUpdated() {
        PaginatedResponse<RecordResponse> records = recordService.getRecords(
                null, null, null, null, null, 0, 1);
        assertFalse(records.getContent().isEmpty());

        Long recordId = records.getContent().get(0).getId();
        UpdateRecordRequest request = UpdateRecordRequest.builder()
                .amount(new BigDecimal("9999.99"))
                .description("Updated description")
                .build();

        RecordResponse updated = recordService.updateRecord(recordId, request);
        assertEquals(new BigDecimal("9999.99"), updated.getAmount());
        assertEquals("Updated description", updated.getDescription());
    }

    @Test
    @Order(5)
    @DisplayName("Soft delete a record")
    void softDeleteRecord_shouldMakeRecordInaccessible() {
        // Create a record first
        CreateRecordRequest request = CreateRecordRequest.builder()
                .amount(new BigDecimal("100.00"))
                .type(RecordType.EXPENSE)
                .category(Category.OTHER)
                .date(LocalDate.now())
                .description("To be deleted")
                .build();
        RecordResponse created = recordService.createRecord(request, "admin@finance.com");

        // Soft delete it
        recordService.softDeleteRecord(created.getId());

        // Should not be found anymore
        assertThrows(ResourceNotFoundException.class,
                () -> recordService.getRecordById(created.getId()));
    }

    @Test
    @Order(6)
    @DisplayName("Get non-existent record throws exception")
    void getRecordById_nonExistent_shouldThrow() {
        assertThrows(ResourceNotFoundException.class,
                () -> recordService.getRecordById(9999L));
    }

    @Test
    @Order(7)
    @DisplayName("Search records by description")
    void getRecords_searchByDescription_shouldReturnMatching() {
        PaginatedResponse<RecordResponse> response = recordService.getRecords(
                null, null, null, null, "salary", 0, 10);

        assertNotNull(response);
        assertFalse(response.getContent().isEmpty());
    }
}
