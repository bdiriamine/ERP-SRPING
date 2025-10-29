package com.segular.controller;

import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/debug")
public class DebugController {

    @Autowired(required = false)
    private OpenAPI openAPI;

    @GetMapping("/springdoc-status")
    public Map<String, Object> getSpringDocStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("springDocAvailable", openAPI != null);
        status.put("springDocVersion", "2.8.5");
        status.put("springBootVersion", "3.5.6");
        status.put("contextPath", "/api");
        status.put("timestamp", new Date());

        if (openAPI != null) {
            status.put("apiTitle", openAPI.getInfo().getTitle());
            status.put("apiVersion", openAPI.getInfo().getVersion());
        }

        return status;
    }

    @GetMapping("/swagger-urls")
    public Map<String, String> getSwaggerUrls() {
        return Map.of(
                "swagger-ui", "http://localhost:8080/api/swagger-ui",
                "api-docs", "http://localhost:8080/api/v3/api-docs",
                "swagger-config", "http://localhost:8080/api/v3/api-docs/swagger-config",
                "debug-status", "http://localhost:8080/api/debug/springdoc-status"
        );
    }
}