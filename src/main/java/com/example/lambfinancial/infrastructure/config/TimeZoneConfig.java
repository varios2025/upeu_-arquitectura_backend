package com.example.lambfinancial.infrastructure.config;

import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import java.util.TimeZone;

/**
 * Configuración de zona horaria para la aplicación.
 * Establece la zona horaria predeterminada para toda la aplicación.
 */
@Configuration
public class TimeZoneConfig {

    @PostConstruct
    public void init() {
        // Establece la zona horaria globalmente en la aplicación
        TimeZone.setDefault(TimeZone.getTimeZone("America/Lima"));
    }
}
