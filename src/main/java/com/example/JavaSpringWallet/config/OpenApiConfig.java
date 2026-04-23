package com.example.JavaSpringWallet.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI walletServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Wallet Service API")
                        .description("REST API для операций кошелька: DEPOSIT / WITHDRAW и получение баланса.")
                        .version("v1")
                        .contact(new Contact()
                                .name("Wallet Team")
                                .email("wallet-team@example.com"))
                        .license(new License()
                                .name("Internal Use")
                                .url("https://example.com/internal")));
    }
}
