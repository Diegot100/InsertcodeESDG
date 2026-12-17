package cl.insercode.eventos.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI documentacion() {
        SecurityScheme rol = new SecurityScheme()
                .type(SecurityScheme.Type.APIKEY)
                .in(SecurityScheme.In.HEADER)
                .name("X-Usuario-Rol");
        return new OpenAPI()
                .info(new Info().title("Microservicio de eventos y alertas").version("1.0.0"))
                .components(new Components().addSecuritySchemes("rol", rol))
                .addSecurityItem(new SecurityRequirement().addList("rol"));
    }
}
