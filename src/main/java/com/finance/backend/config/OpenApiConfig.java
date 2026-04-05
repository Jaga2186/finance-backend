package com.finance.backend.config;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        scheme = "bearer"
)
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Finance Dashboard API")
                        .version("1.0.0")
                        .description("""
                                Backend API for the Finance Dashboard System.
                                
                                This API provides endpoints for:
                                - **Authentication**: Register and login with JWT tokens
                                - **User Management**: CRUD operations with role-based access
                                - **Financial Records**: Create, read, update, and soft-delete transactions
                                - **Dashboard Analytics**: Summary, category breakdowns, and monthly trends
                                
                                ## Roles
                                - **VIEWER**: Can view dashboard data and records
                                - **ANALYST**: Can view records and access insights/summaries
                                - **ADMIN**: Full management access (CRUD on records and users)
                                """)
                        .contact(new Contact()
                                .name("Finance Backend Team"))
                        .license(new License()
                                .name("MIT")));
    }
}
