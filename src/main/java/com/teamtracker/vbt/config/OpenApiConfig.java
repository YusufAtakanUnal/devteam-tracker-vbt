package com.teamtracker.vbt.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI devTeamOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("DevTeam Tracker API")
                .description("Takim ve gorev takip uygulamasi REST API")
                .version("v1"));
    }
}
