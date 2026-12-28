package com.eshop.product.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {
    @Bean
    public OpenAPI productApiOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("eShop Product API")
                .description("Product catalog API. Use the paginated list endpoint to browse products.")
                .version("1.0.0"));
    }
}
