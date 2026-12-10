package com.darwin.payment.configs;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Payment API")
                        .description("""
                                API REST para gerenciamento de pagamentos.

                                Funcionalidades disponíveis:
                                - Criação de pagamentos.
                                - Consulta de pagamentos.
                                - Consulta de pagamentos por identificador.
                                - Estorno de pagamentos autorizados.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Payment API")
                        )
                );
    }
}