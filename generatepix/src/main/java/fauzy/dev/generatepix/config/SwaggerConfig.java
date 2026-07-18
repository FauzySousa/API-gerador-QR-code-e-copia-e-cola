package fauzy.dev.generatepix.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Generate Pix API")
                        .version("1.0")
                        .description("API para geração e gerenciamento de cobranças Pix Estáticas em conformidade com o Banco Central.")
                        .contact(new Contact()
                                .name("Fauzy Denisson Rodrigues de Sousa")
                                .email("fauzydev9@exemplo.com")));
    }
}