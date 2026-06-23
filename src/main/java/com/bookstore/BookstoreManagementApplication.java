package com.bookstore;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(
    info = @Info(
        title = "Bookstore Management System API",
        version = "1.0.0",
        description = "Advanced REST API for managing online bookstore with JWT authentication",
        contact = @Contact(
            name = "Shubhang Mishra",
            url = "https://github.com/shubhangmishra"
        )
    ),
    security = @SecurityRequirement(name = "BearerAuth")
)
@SecurityScheme(
    name = "BearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT",
    description = "Enter JWT token",
    in = SecuritySchemeIn.HEADER
)
public class BookstoreManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookstoreManagementApplication.class, args);
    }
}
