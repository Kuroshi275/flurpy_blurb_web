package com.flurpyblurb.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/** Опис API для Swagger UI: http://localhost:8080/swagger-ui.html */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Flurpy Blurb API",
        version = "1.0",
        description = "REST API гри Flurpy Blurb. Щоб викликати захищені методи: "
                + "POST /api/auth/login -> скопіюйте token -> кнопка Authorize."))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {
}
