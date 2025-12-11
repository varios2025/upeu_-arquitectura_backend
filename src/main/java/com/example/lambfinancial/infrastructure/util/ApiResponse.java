package com.example.lambfinancial.infrastructure.util;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * Clase de utilidad para estandarizar las respuestas de la API.
 * Proporciona una estructura consistente para todas las respuestas,
 * incluyendo estado, mensaje, timestamp y datos.
 */
@Data
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private LocalDateTime timestamp;
    private T data;

    /**
     * Crea una respuesta exitosa con datos.
     *
     * @param data Datos a incluir en la respuesta
     * @param message Mensaje descriptivo
     * @param <T> Tipo de datos
     * @return ApiResponse con estado exitoso
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(true);
        response.setMessage(message);
        response.setTimestamp(LocalDateTime.now());
        response.setData(data);
        return response;
    }

    /**
     * Crea una respuesta exitosa con datos y mensaje predeterminado.
     *
     * @param data Datos a incluir en la respuesta
     * @param <T> Tipo de datos
     * @return ApiResponse con estado exitoso
     */
    public static <T> ApiResponse<T> success(T data) {
        return success(data, "Operación exitosa");
    }

    /**
     * Crea una respuesta de error.
     *
     * @param message Mensaje de error
     * @param <T> Tipo de datos
     * @return ApiResponse con estado de error
     */
    public static <T> ApiResponse<T> error(String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setMessage(message);
        response.setTimestamp(LocalDateTime.now());
        return response;
    }
}
