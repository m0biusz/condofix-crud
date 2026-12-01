package br.edu.unoesc.condofix.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI condoFixOpenApi() {
        return new OpenAPI()
            .info(new Info().title("CondoFix API").version("1.0.0")
                .description("CRUD de condomínios, unidades, usuários, categorias e chamados"))
            .addSecurityItem(new SecurityRequirement().addList("basicAuth"))
            .components(new Components().addSecuritySchemes("basicAuth", new SecurityScheme()
                .type(SecurityScheme.Type.HTTP).scheme("basic")));
    }
}
