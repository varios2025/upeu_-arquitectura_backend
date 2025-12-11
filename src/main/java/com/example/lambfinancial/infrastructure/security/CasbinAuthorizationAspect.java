package com.example.lambfinancial.infrastructure.security;

import com.example.lambfinancial.infrastructure.security.util.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.casbin.jcasbin.main.Enforcer;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.List;

/**
 * Aspecto que intercepta las llamadas a métodos anotados con @CasbinAuthorize
 * y verifica los permisos usando Casbin.
 */
@Aspect
@Component
@Slf4j
public class CasbinAuthorizationAspect {

    private final Enforcer enforcer;

    /**
     * Constructor que inicializa el enforcer de Casbin.
     * 
     * @param enforcer El enforcer de Casbin inyectado por Spring
     */
    public CasbinAuthorizationAspect(Enforcer enforcer) {
        this.enforcer = enforcer;
    }

    /**
     * Intercepta las llamadas a métodos anotados con @CasbinAuthorize
     * y verifica los permisos usando Casbin.
     */
    @Around("@annotation(com.example.lambfinancial.infrastructure.security.CasbinAuthorize)")
    public Object authorize(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        
        // Obtener la anotación
        CasbinAuthorize casbinAuthorize = method.getAnnotation(CasbinAuthorize.class);
        String resource = casbinAuthorize.resource();
        String action = casbinAuthorize.action();
        
        // 1. Verificar permisos específicos de usuario
        String userId = SecurityUtils.getCurrentUserId();
        boolean hasPermission = false;
        
        if (userId != null) {
            log.debug("Verificando permisos específicos para el usuario: {} en el recurso: {} con acción: {}", 
                    userId, resource, action);
            
            if (enforcer.enforce(userId, resource, action)) {
                log.debug("Acceso permitido para el usuario específico {} al recurso {} con acción {}", 
                        userId, resource, action);
                hasPermission = true;
            } else {
                log.debug("Usuario {} no tiene permisos específicos para {} {}, verificando roles...", 
                        userId, resource, action);
            }
        }
        
        // 2. Si no tiene permisos específicos, verificar permisos basados en roles
        if (!hasPermission) {
            // Obtener los roles del usuario actual
            List<String> roles = SecurityUtils.getCurrentUserRoles();
            if (roles.isEmpty()) {
                log.warn("No se encontraron roles para el usuario actual");
                throw new AccessDeniedException("No tiene permisos para acceder a este recurso");
            }
            
            // Verificar si alguno de los roles tiene permiso
            for (String role : roles) {
                if (enforcer.enforce(role, resource, action)) {
                    log.debug("Acceso permitido para el rol {} al recurso {} con acción {}", 
                            role, resource, action);
                    hasPermission = true;
                    break;
                }
            }
        }
        
        if (!hasPermission) {
            //String errorMessage = String.format("Acceso denegado para el recurso '%s' con acción '%s'", resource, action);            
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.FORBIDDEN, 
                    String.format("Acceso denegado'")
            );
        }
        
        log.debug("Acceso permitido al recurso {} con acción {}", 
                resource, action);
        
        // Continuar con la ejecución del método
        return joinPoint.proceed();
    }
}
