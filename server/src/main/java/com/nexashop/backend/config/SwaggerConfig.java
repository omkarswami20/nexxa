package com.nexashop.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI nexaShopOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("NexaShop API")
                        .description("Backend API for the NexaShop store. Log in through an Authentication endpoint, "
                                + "then press Authorize and paste the token. Roles: customer, seller, admin. "
                                + "Every path also works without the /v1 segment.")
                        .version("1.0"))
                .addServersItem(new io.swagger.v3.oas.models.servers.Server()
                        .url("/")
                        .description("This server"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
