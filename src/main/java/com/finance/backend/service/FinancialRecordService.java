package com.finance.backend.service;

import com.finance.backend.dto.request.CreateRecordRequest;
import com.finance.backend.dto.request.UpdateRecordRequest;
import com.finance.backend.dto.response.PaginatedResponse;
import com.finance.backend.dto.response.RecordResponse;
import com.finance.backend.entity.FinancialRecord;
import com.finance.backend.entity.User;
import com.finance.backend.entity.enums.Category;
import com.finance.backend.entity.enums.RecordType;
import com.finance.backend.exception.ResourceNotFoundException;
import com.finance.backend.repository.FinancialRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FinancialRecordService {

    private final FinancialRecordRepository recordRepository;
    private final UserService userService;

    @Transactional
    public RecordResponse createRecord(CreateRecordRequest request, String userEmail) {
        User user = userService.findUserByEmail(userEmail);

        FinancialRecord record = FinancialRecord.builder()
                .amount(request.getAmount())
                .type(request.getType())
                .category(request.getCategory())
                .date(request.getDate())
                .description(request.getDescription())
                .createdBy(user)
                .build();

        record = recordRepository.save(record);
        return RecordResponse.from(record);
    }

    public RecordResponse getRecordById(Long id) {
        FinancialRecord record = findActiveRecordById(id);
        return RecordResponse.from(record);
    }

    public PaginatedResponse<RecordResponse> getRecords(
            RecordType type, Category category,
            LocalDate startDate, LocalDate endDate,
            String search, int page, int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<FinancialRecord> recordPage = recordRepository.findAllWithFilters(
                type, category, startDate, endDate, search, pageable);

        List<RecordResponse> content = recordPage.getContent().stream()
                .map(RecordResponse::from)
                .toList();

        return PaginatedResponse.from(recordPage, content);
    }

    @Transactional
    public RecordResponse updateRecord(Long id, UpdateRecordRequest request) {
        FinancialRecord record = findActiveRecordById(id);

        if (request.getAmount() != null) record.setAmount(request.getAmount());
        if (request.getType() != null) record.setType(request.getType());
        if (request.getCategory() != null) record.setCategory(request.getCategory());
        if (request.getDate() != null) record.setDate(request.getDate());
        if (request.getDescription() != null) record.setDescription(request.getDescription());

        record = recordRepository.save(record);
        return RecordResponse.from(record);
    }

    @Transactional
    public void softDeleteRecord(Long id) {
        FinancialRecord record = findActiveRecordById(id);
        record.setDeletedAt(LocalDateTime.now());
        recordRepository.save(record);
    }

    private FinancialRecord findActiveRecordById(Long id) {
        return recordRepository.findActiveById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Financial record", "id", id));
    }
}
