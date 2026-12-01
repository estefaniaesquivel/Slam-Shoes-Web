package com.slamshoes.config;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// REFACTOR: Replace Magic Literal
// RAZON: Antes el único origen permitido estaba escrito en el código ("http://localhost:5173"), así que el FrontEnd
// desplegado en Render (otro dominio) era bloqueado por el navegador. Ahora los orígenes vienen de la propiedad
// cors.allowed-origins (variable de entorno CORS_ALLOWED_ORIGINS, separados por comas); sin definirla sigue
// permitiendo solo http://localhost:5173, igual que antes.

@Configuration
public class CorsConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer(@Value("${cors.allowed-origins:http://localhost:5173}") String origenes) {
        String[] permitidos = Arrays.stream(origenes.split(","))
                .map(String::trim)
                .map(o -> o.replaceAll("/+$", "")) // el navegador envía el origen sin "/" final
                .filter(o -> !o.isEmpty())
                .toArray(String[]::new);
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**") // Aplica para todas las rutas de la API
                        .allowedOrigins(permitidos) // Frontend de Vue (local y desplegado)
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // Métodos HTTP permitidos
                        .allowedHeaders("*");
            }
        };
    }
}
