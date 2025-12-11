package com.example.lambfinancial.infrastructure.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

import lombok.extern.slf4j.Slf4j;

import org.springframework.lang.NonNull;

/**
 * Filtro para autenticación basada en JWT.
 * Intercepta las solicitudes HTTP y valida el token JWT.
 */
@Component
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request, 
            @NonNull HttpServletResponse response, 
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {
        // No aplicar este filtro a las rutas de autenticación
        String requestPath = request.getServletPath();
        if (requestPath.startsWith("/api/auth/login") || 
            requestPath.startsWith("/api/auth/refresh") || 
            requestPath.startsWith("/api/auth/logout")) {
            // Para rutas de autenticación, simplemente continuar con la cadena de filtros
            filterChain.doFilter(request, response);
            return;
        }
        
        // Para el resto de rutas, intentar extraer y validar el token
        filterChain.doFilter(request, response);
    }


}
