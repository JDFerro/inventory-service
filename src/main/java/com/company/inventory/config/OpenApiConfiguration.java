package com.company.inventory.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Metadata shown at the top of the Swagger UI (/docs). */
@Configuration
public class OpenApiConfiguration {

    @Bean
    OpenAPI inventoryOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Inventory Service API")
                .version("1.0.0")
                .description("Product catalog and stock ledger. Stock is derived from immutable "
                        + "movements, so products can be created without stock and stock can be "
                        + "increased at any later time."));
    }
}
