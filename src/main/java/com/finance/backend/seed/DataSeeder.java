package com.finance.backend.seed;

import com.finance.backend.entity.FinancialRecord;
import com.finance.backend.entity.User;
import com.finance.backend.entity.enums.*;
import com.finance.backend.repository.FinancialRecordRepository;
import com.finance.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final FinancialRecordRepository recordRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database already seeded. Skipping.");
            return;
        }

        log.info("Seeding database with sample data...");

        // Create users with different roles
        User admin = userRepository.save(User.builder()
                .name("Admin User")
                .email("admin@finance.com")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .status(UserStatus.ACTIVE)
                .build());

        User analyst = userRepository.save(User.builder()
                .name("Analyst User")
                .email("analyst@finance.com")
                .password(passwordEncoder.encode("analyst123"))
                .role(Role.ANALYST)
                .status(UserStatus.ACTIVE)
                .build());

        User viewer = userRepository.save(User.builder()
                .name("Viewer User")
                .email("viewer@finance.com")
                .password(passwordEncoder.encode("viewer123"))
                .role(Role.VIEWER)
                .status(UserStatus.ACTIVE)
                .build());

        userRepository.save(User.builder()
                .name("Inactive User")
                .email("inactive@finance.com")
                .password(passwordEncoder.encode("inactive123"))
                .role(Role.VIEWER)
                .status(UserStatus.INACTIVE)
                .build());

        // Create sample financial records
        List<FinancialRecord> records = List.of(
                FinancialRecord.builder()
                        .amount(new BigDecimal("5000.00"))
                        .type(RecordType.INCOME)
                        .category(Category.SALARY)
                        .date(LocalDate.now().minusDays(30))
                        .description("Monthly salary - January")
                        .createdBy(admin)
                        .build(),
                FinancialRecord.builder()
                        .amount(new BigDecimal("1200.00"))
                        .type(RecordType.EXPENSE)
                        .category(Category.RENT)
                        .date(LocalDate.now().minusDays(28))
                        .description("Office rent payment")
                        .createdBy(admin)
                        .build(),
                FinancialRecord.builder()
                        .amount(new BigDecimal("150.00"))
                        .type(RecordType.EXPENSE)
                        .category(Category.FOOD)
                        .date(LocalDate.now().minusDays(25))
                        .description("Team lunch")
                        .createdBy(admin)
                        .build(),
                FinancialRecord.builder()
                        .amount(new BigDecimal("2000.00"))
                        .type(RecordType.INCOME)
                        .category(Category.FREELANCE)
                        .date(LocalDate.now().minusDays(20))
                        .description("Freelance project payment")
                        .createdBy(admin)
                        .build(),
                FinancialRecord.builder()
                        .amount(new BigDecimal("80.00"))
                        .type(RecordType.EXPENSE)
                        .category(Category.TRANSPORT)
                        .date(LocalDate.now().minusDays(18))
                        .description("Taxi and metro expenses")
                        .createdBy(admin)
                        .build(),
                FinancialRecord.builder()
                        .amount(new BigDecimal("200.00"))
                        .type(RecordType.EXPENSE)
                        .category(Category.UTILITIES)
                        .date(LocalDate.now().minusDays(15))
                        .description("Electricity and internet bill")
                        .createdBy(admin)
                        .build(),
                FinancialRecord.builder()
                        .amount(new BigDecimal("500.00"))
                        .type(RecordType.INCOME)
                        .category(Category.INVESTMENTS)
                        .date(LocalDate.now().minusDays(10))
                        .description("Stock dividends")
                        .createdBy(admin)
                        .build(),
                FinancialRecord.builder()
                        .amount(new BigDecimal("300.00"))
                        .type(RecordType.EXPENSE)
                        .category(Category.SHOPPING)
                        .date(LocalDate.now().minusDays(7))
                        .description("Office supplies purchase")
                        .createdBy(admin)
                        .build(),
                FinancialRecord.builder()
                        .amount(new BigDecimal("120.00"))
                        .type(RecordType.EXPENSE)
                        .category(Category.ENTERTAINMENT)
                        .date(LocalDate.now().minusDays(5))
                        .description("Team building event")
                        .createdBy(admin)
                        .build(),
                FinancialRecord.builder()
                        .amount(new BigDecimal("5000.00"))
                        .type(RecordType.INCOME)
                        .category(Category.SALARY)
                        .date(LocalDate.now().minusDays(2))
                        .description("Monthly salary - February")
                        .createdBy(admin)
                        .build(),
                FinancialRecord.builder()
                        .amount(new BigDecimal("450.00"))
                        .type(RecordType.EXPENSE)
                        .category(Category.HEALTHCARE)
                        .date(LocalDate.now().minusDays(1))
                        .description("Health insurance premium")
                        .createdBy(admin)
                        .build(),
                FinancialRecord.builder()
                        .amount(new BigDecimal("350.00"))
                        .type(RecordType.EXPENSE)
                        .category(Category.EDUCATION)
                        .date(LocalDate.now())
                        .description("Online course subscription")
                        .createdBy(admin)
                        .build()
        );

        recordRepository.saveAll(records);
        log.info("Database seeded successfully with {} users and {} records",
                4, records.size());
        log.info("=== Test Credentials ===");
        log.info("Admin:   admin@finance.com / admin123");
        log.info("Analyst: analyst@finance.com / analyst123");
        log.info("Viewer:  viewer@finance.com / viewer123");
    }
}
