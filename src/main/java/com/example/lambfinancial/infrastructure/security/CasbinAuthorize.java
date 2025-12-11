package com.example.lambfinancial.infrastructure.security;

import java.lang.annotation.*;

/**
 * Anotación para autorizar acceso a recursos usando Casbin.
 * Se aplica a nivel de método y permite especificar el recurso y la acción requerida.
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CasbinAuthorize {
    /**
     * El recurso (objeto) que se está protegiendo
     */
    String resource();
    
    /**
     * La acción que se intenta realizar sobre el recurso
     */
    String action();
}
