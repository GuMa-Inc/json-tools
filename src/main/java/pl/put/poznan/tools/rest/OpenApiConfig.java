package pl.put.poznan.tools.rest;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI metadata configuration for the JSON tools REST API.
 */
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "JSON Tools API",
                version = "0.1",
                description = "REST API for minifying, formatting, filtering, and comparing JSON documents."
        )
)
public class OpenApiConfig {
}