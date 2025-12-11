# Migración a Clean Architecture - Lamb Financial

## Estructura del Proyecto

La aplicación ha sido migrada a Clean Architecture, siguiendo los principios de separación de capas y responsabilidades. La nueva estructura del proyecto es la siguiente:

```
src/main/java/com/example/lambfinancial/
├── application/
│   └── usecase/           # Casos de uso que implementan la lógica de negocio
├── domain/
│   ├── model/             # Modelos de dominio
│   ├── repository/        # Interfaces de repositorio
│   └── service/           # Interfaces de servicio
├── infrastructure/
│   ├── config/            # Configuraciones de la aplicación
│   ├── persistence/
│   │   ├── entity/        # Entidades JPA
│   │   ├── mapper/        # Mappers entre entidades y modelos
│   │   └── repository/    # Implementaciones de repositorios
│   ├── security/          # Componentes de seguridad
│   └── service/
│       └── impl/          # Implementaciones de servicios
├── interfaces/
│   ├── dto/               # Data Transfer Objects
│   │   └── mapper/        # Mappers entre DTOs y modelos
│   └── rest/
│       ├── controller/    # Controladores REST
│       └── exception/     # Manejo de excepciones
└── LambFinancialApplication.java
```

## Principios de Clean Architecture Implementados

1. **Independencia de Frameworks**: El dominio no depende de ningún framework externo.
2. **Testabilidad**: Cada capa puede ser probada de forma independiente.
3. **Independencia de la UI**: La lógica de negocio no depende de la interfaz de usuario.
4. **Independencia de la Base de Datos**: El dominio no conoce los detalles de persistencia.
5. **Independencia de Agentes Externos**: El dominio no depende de servicios externos como Keycloak.

## Mejoras Implementadas

### 1. Separación Clara de Capas

- **Dominio**: Contiene las entidades de negocio y las reglas de negocio.
- **Aplicación**: Orquesta el flujo de datos entre el dominio y la infraestructura.
- **Infraestructura**: Implementa las interfaces definidas en el dominio.
- **Interfaces**: Maneja la comunicación con el exterior (API REST, UI).

### 2. Uso de Mappers con MapStruct

Se ha implementado MapStruct para simplificar el mapeo entre:
- Entidades JPA y modelos de dominio
- Modelos de dominio y DTOs

Esto reduce el código boilerplate y mantiene la separación de capas.

### 3. Manejo Centralizado de Excepciones

Se ha implementado un manejador global de excepciones que proporciona respuestas de error consistentes en toda la aplicación.

### 4. Documentación con Swagger/OpenAPI

Se ha mejorado la documentación de la API utilizando anotaciones de Swagger/OpenAPI, incluyendo:
- Información detallada de endpoints
- Esquemas de seguridad
- Descripciones de parámetros y respuestas

### 5. Validación de DTOs

Se han implementado validaciones en los DTOs utilizando Bean Validation, lo que mejora la robustez de la API.

## Cómo Funciona

### Flujo de Datos

1. **Controlador REST** recibe una solicitud HTTP y convierte los DTOs a modelos de dominio.
2. **Caso de Uso** procesa la solicitud utilizando servicios del dominio.
3. **Servicio de Dominio** implementa la lógica de negocio.
4. **Repositorio** persiste los cambios en la base de datos.
5. **Controlador REST** convierte los modelos de dominio a DTOs y devuelve la respuesta.

### Sincronización con Keycloak

La sincronización con Keycloak se mantiene, pero ahora está encapsulada en la capa de infraestructura, lo que permite:
- Cambiar la implementación de autenticación sin afectar al dominio
- Probar la lógica de negocio sin depender de Keycloak

## Próximos Pasos

1. Migrar el resto de los módulos a Clean Architecture
2. Implementar pruebas unitarias para cada capa
3. Mejorar la documentación de la API
4. Implementar caché para mejorar el rendimiento
