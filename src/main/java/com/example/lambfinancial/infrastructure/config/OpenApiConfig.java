package com.example.lambfinancial.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

/**
 * Configuración personalizada de Swagger/OpenAPI para la documentación de la API.
 * Define la información general, servidores disponibles y esquemas de seguridad.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Configura la documentación OpenAPI con información detallada sobre la API,
     * incluyendo servidores disponibles y configuración de seguridad JWT.
     *
     * @return Configuración personalizada de OpenAPI
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Lamb Financial API")
                        .description("API para gestión financiera siguiendo los principios de Clean Architecture")
                        .version("1.0.0")
                        .termsOfService("https://www.lambfinancial.com/terms")
                        .contact(new Contact()
                                .name("Equipo de Desarrollo")
                                .url("https://www.lambfinancial.com")
                                .email("dev@lambfinancial.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .servers(Arrays.asList(
                        new Server().url("http://localhost:9090").description("Servidor de Desarrollo"),
                        new Server().url("https://api.lambfinancial.com").description("Servidor de Producción")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Utilice un token JWT para autenticarse")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
