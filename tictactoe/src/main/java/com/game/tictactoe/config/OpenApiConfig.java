package com.game.tictactoe.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger configuration for API documentation.
 * Access Swagger UI at: http://localhost:8080/swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI ticTacToeOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Multiplayer Tic-Tac-Toe API")
                        .description("A production-grade REST API for playing multiplayer Tic-Tac-Toe. "
                                + "Supports game creation, joining, move validation, win/draw detection, "
                                + "move history, and game restart.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Tic-Tac-Toe API")
                                .email("dev@tictactoe.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")));
    }
}
