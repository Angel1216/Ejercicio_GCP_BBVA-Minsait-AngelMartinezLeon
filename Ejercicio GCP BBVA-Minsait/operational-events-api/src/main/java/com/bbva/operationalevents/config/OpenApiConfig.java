package com.bbva.operationalevents.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI operationalEventsOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Operational Events API")
                        .description("API para registrar, consultar y eliminar eventos operativos, y consultar resúmenes por cuenta")
                        .version("1.1.0"));
    }
}
