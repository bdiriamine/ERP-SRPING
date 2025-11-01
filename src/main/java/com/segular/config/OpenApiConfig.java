package com.segular.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.ExternalDocumentation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI erpOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("🏢 ERP Management API")
                        .description("Elegant and fully documented ERP system API built with Spring Boot 3 & Spring Security.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Segular Dev Team")
                                .email("support@segular.com")
                                .url("https://segular.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .externalDocs(new ExternalDocumentation()
                        .description("Full project documentation")
                        .url("https://github.com/segular/erp"))
                .servers(List.of(
                        new Server().url("http://localhost:8081/api").description("Local Server"),
                        new Server().url("https://api.segular.com").description("Production Server")
                ));
    }
}
