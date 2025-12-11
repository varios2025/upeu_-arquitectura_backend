# Lamb Financial

## Introducción

Lamb Financial es una aplicación de gestión financiera empresarial construida con Java Spring Boot, diseñada para proporcionar una plataforma robusta y escalable para la administración de recursos financieros. El proyecto implementa una arquitectura moderna y mantenible que facilita el desarrollo, pruebas y evolución continua del sistema.

## Arquitectura

Este proyecto implementa **Clean Architecture**, un enfoque de diseño de software que separa las preocupaciones en capas concéntricas, cada una con su propia responsabilidad y reglas de dependencia. Las dependencias siempre apuntan hacia adentro, hacia el dominio central, lo que garantiza que los cambios en las capas externas no afecten a las capas internas.

![Clean Architecture](https://blog.cleancoder.com/uncle-bob/images/2012-08-13-the-clean-architecture/CleanArchitecture.jpg)

### Beneficios de Clean Architecture

- **Independencia de frameworks**: El núcleo de la aplicación no depende de la existencia de bibliotecas externas.
- **Testabilidad**: Las reglas de negocio pueden probarse sin UI, base de datos o cualquier elemento externo.
- **Independencia de la UI**: La interfaz de usuario puede cambiar fácilmente sin afectar al resto del sistema.
- **Independencia de la base de datos**: La lógica de negocio no está vinculada a una base de datos específica.
- **Independencia de cualquier agencia externa**: Las reglas de negocio no conocen nada del mundo exterior.

## Estructura del Proyecto

```
com.example.lambfinancial/
├── application/           # Casos de uso de la aplicación
│   └── usecase/           # Implementaciones de casos de uso
├── domain/                # Núcleo de la aplicación
│   ├── exception/         # Excepciones de dominio
│   ├── model/             # Entidades y objetos de valor
│   ├── repository/        # Interfaces de repositorio
│   └── service/           # Interfaces de servicio
├── infrastructure/        # Implementaciones técnicas
│   ├── config/            # Configuraciones de la aplicación
│   ├── persistence/       # Implementaciones de persistencia
│   ├── security/          # Configuración de seguridad
│   ├── seeder/            # Inicializadores de datos
│   ├── service/           # Implementaciones de servicios
│   └── util/              # Utilidades
└── interfaces/            # Adaptadores de entrada/salida
    ├── controller/        # Controladores REST
    ├── dto/               # Objetos de transferencia de datos
    ├── exception/         # Manejadores de excepciones
    ├── mapper/            # Conversores DTO-Entidad
    └── rest/              # Configuraciones REST
```

## Conceptos Clave Aplicados

### Separación de Capas

- **Capa de Dominio**: Contiene las entidades de negocio, interfaces de repositorio y servicios que definen el núcleo de la aplicación.
- **Capa de Aplicación**: Contiene los casos de uso que orquestan el flujo de datos hacia y desde las entidades de dominio.
- **Capa de Infraestructura**: Contiene implementaciones concretas de las interfaces definidas en el dominio (repositorios, servicios).
- **Capa de Interfaces**: Contiene los controladores, DTOs y mappers que permiten la comunicación con el mundo exterior.

### Inyección de Dependencias

El proyecto utiliza Spring para la inyección de dependencias, lo que permite:
- Desacoplar la creación de objetos de su uso
- Facilitar el testing mediante mocks
- Implementar el principio de inversión de dependencias (DIP)

### DTOs (Data Transfer Objects)

Los DTOs se utilizan para:
- Transferir datos entre la capa de interfaces y la capa de aplicación
- Ocultar detalles de implementación de las entidades de dominio
- Adaptar la representación de datos a las necesidades específicas de la interfaz

### Casos de Uso

Los casos de uso representan las operaciones que la aplicación puede realizar:
- Encapsulan la lógica de negocio específica de cada operación
- Orquestan el flujo de datos entre las interfaces y el dominio
- Mantienen la lógica de negocio independiente de los detalles de implementación

### Entidades e Interfaces

- **Entidades**: Representan los conceptos centrales del dominio con sus reglas de negocio
- **Interfaces**: Definen contratos que deben ser implementados por las capas externas

## Buenas Prácticas Recomendadas

1. **Respeta las dependencias**: Las dependencias siempre deben apuntar hacia el centro (dominio).
2. **Usa interfaces**: Define interfaces en la capa de dominio e impleméntalas en la capa de infraestructura.
3. **Mantén el dominio limpio**: No introduzcas dependencias externas en la capa de dominio.
4. **Usa mappers**: Convierte entre DTOs y entidades de dominio usando mappers dedicados.
5. **Centraliza la lógica de negocio**: Coloca toda la lógica de negocio en los casos de uso y entidades de dominio.
6. **Maneja excepciones adecuadamente**: Define excepciones de dominio y tradúcelas a respuestas HTTP en la capa de interfaces.
7. **Documenta tu código**: Usa JavaDoc para documentar clases, interfaces y métodos.
8. **Escribe pruebas unitarias**: Prueba cada capa de forma independiente.

## Guía Rápida para Desarrolladores

### Ejemplo de CRUD con Clean Architecture

A continuación, se muestra un ejemplo simplificado de cómo implementar un CRUD completo para una entidad siguiendo Clean Architecture:

#### 1. Definir la Entidad de Dominio

```java
// domain/model/Document.java
package com.example.lambfinancial.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Document {
    private Long id;
    private String name;
    private String description;
    private String contentType;
    private byte[] content;
    private Long size;
}
```

#### 2. Definir la Interfaz del Repositorio

```java
// domain/repository/DocumentRepository.java
package com.example.lambfinancial.domain.repository;

import com.example.lambfinancial.domain.model.Document;
import java.util.List;
import java.util.Optional;

public interface DocumentRepository {
    Document save(Document document);
    Optional<Document> findById(Long id);
    List<Document> findAll();
    void deleteById(Long id);
}
```

#### 3. Definir la Interfaz del Servicio

```java
// domain/service/DocumentService.java
package com.example.lambfinancial.domain.service;

import com.example.lambfinancial.domain.model.Document;
import java.util.List;
import java.util.Optional;

public interface DocumentService {
    Document saveDocument(Document document);
    Optional<Document> getDocumentById(Long id);
    List<Document> getAllDocuments();
    void deleteDocument(Long id);
}
```

#### 4. Implementar el Caso de Uso

```java
// application/usecase/DocumentUseCase.java
package com.example.lambfinancial.application.usecase;

import com.example.lambfinancial.domain.model.Document;
import com.example.lambfinancial.domain.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DocumentUseCase {
    private final DocumentService documentService;

    public Document createDocument(Document document) {
        return documentService.saveDocument(document);
    }

    public Optional<Document> getDocument(Long id) {
        return documentService.getDocumentById(id);
    }

    public List<Document> getAllDocuments() {
        return documentService.getAllDocuments();
    }

    public Document updateDocument(Long id, Document document) {
        document.setId(id);
        return documentService.saveDocument(document);
    }

    public void deleteDocument(Long id) {
        documentService.deleteDocument(id);
    }
}
```

#### 5. Implementar la Entidad JPA

```java
// infrastructure/persistence/entity/DocumentEntity.java
package com.example.lambfinancial.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "documents")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private String description;
    private String contentType;
    
    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(columnDefinition = "BYTEA")
    private byte[] content;
    
    private Long size;
}
```

#### 6. Implementar el Repositorio JPA

```java
// infrastructure/persistence/repository/DocumentJpaRepository.java
package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.infrastructure.persistence.entity.DocumentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentJpaRepository extends JpaRepository<DocumentEntity, Long> {
}
```

#### 7. Implementar el Mapper de Entidad

```java
// infrastructure/persistence/mapper/DocumentMapper.java
package com.example.lambfinancial.infrastructure.persistence.mapper;

import com.example.lambfinancial.domain.model.Document;
import com.example.lambfinancial.infrastructure.persistence.entity.DocumentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DocumentMapper {
    DocumentMapper INSTANCE = Mappers.getMapper(DocumentMapper.class);

    Document entityToModel(DocumentEntity entity);
    DocumentEntity modelToEntity(Document model);
    List<Document> entitiesToModels(List<DocumentEntity> entities);
}
```

#### 8. Implementar el Repositorio

```java
// infrastructure/persistence/repository/DocumentRepositoryImpl.java
package com.example.lambfinancial.infrastructure.persistence.repository;

import com.example.lambfinancial.domain.model.Document;
import com.example.lambfinancial.domain.repository.DocumentRepository;
import com.example.lambfinancial.infrastructure.persistence.entity.DocumentEntity;
import com.example.lambfinancial.infrastructure.persistence.mapper.DocumentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class DocumentRepositoryImpl implements DocumentRepository {
    private final DocumentJpaRepository documentJpaRepository;
    private final DocumentMapper documentMapper;

    @Override
    public Document save(Document document) {
        DocumentEntity entity = documentMapper.modelToEntity(document);
        DocumentEntity savedEntity = documentJpaRepository.save(entity);
        return documentMapper.entityToModel(savedEntity);
    }

    @Override
    public Optional<Document> findById(Long id) {
        return documentJpaRepository.findById(id)
                .map(documentMapper::entityToModel);
    }

    @Override
    public List<Document> findAll() {
        return documentMapper.entitiesToModels(documentJpaRepository.findAll());
    }

    @Override
    public void deleteById(Long id) {
        documentJpaRepository.deleteById(id);
    }
}
```

#### 9. Implementar el Servicio

```java
// infrastructure/service/DocumentServiceImpl.java
package com.example.lambfinancial.infrastructure.service;

import com.example.lambfinancial.domain.model.Document;
import com.example.lambfinancial.domain.repository.DocumentRepository;
import com.example.lambfinancial.domain.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {
    private final DocumentRepository documentRepository;

    @Override
    @Transactional
    public Document saveDocument(Document document) {
        return documentRepository.save(document);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Document> getDocumentById(Long id) {
        return documentRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Document> getAllDocuments() {
        return documentRepository.findAll();
    }

    @Override
    @Transactional
    public void deleteDocument(Long id) {
        documentRepository.deleteById(id);
    }
}
```

#### 10. Definir el DTO

```java
// interfaces/dto/DocumentDTO.java
package com.example.lambfinancial.interfaces.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentDTO {
    private Long id;
    private String name;
    private String description;
    private String contentType;
    private Long size;
}
```

#### 11. Implementar el Mapper de DTO

```java
// interfaces/mapper/DocumentDTOMapper.java
package com.example.lambfinancial.interfaces.mapper;

import com.example.lambfinancial.domain.model.Document;
import com.example.lambfinancial.interfaces.dto.DocumentDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DocumentDTOMapper {
    DocumentDTOMapper INSTANCE = Mappers.getMapper(DocumentDTOMapper.class);

    @Mapping(target = "content", ignore = true)
    DocumentDTO modelToDto(Document model);
    
    Document dtoToModel(DocumentDTO dto);
    
    List<DocumentDTO> modelsToDtos(List<Document> models);
}
```

#### 12. Implementar el Controlador

```java
// interfaces/controller/DocumentController.java
package com.example.lambfinancial.interfaces.controller;

import com.example.lambfinancial.application.usecase.DocumentUseCase;
import com.example.lambfinancial.domain.model.Document;
import com.example.lambfinancial.interfaces.dto.DocumentDTO;
import com.example.lambfinancial.interfaces.mapper.DocumentDTOMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
@Tag(name = "Documents", description = "API para la gestión de documentos")
public class DocumentController {
    private final DocumentUseCase documentUseCase;
    private final DocumentDTOMapper documentDTOMapper;

    @PostMapping
    @Operation(summary = "Crear un nuevo documento")
    public ResponseEntity<DocumentDTO> createDocument(@RequestBody DocumentDTO documentDTO) {
        Document document = documentDTOMapper.dtoToModel(documentDTO);
        Document createdDocument = documentUseCase.createDocument(document);
        return new ResponseEntity<>(documentDTOMapper.modelToDto(createdDocument), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un documento por ID")
    public ResponseEntity<DocumentDTO> getDocument(@PathVariable Long id) {
        return documentUseCase.getDocument(id)
                .map(document -> ResponseEntity.ok(documentDTOMapper.modelToDto(document)))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Documento no encontrado"));
    }

    @GetMapping
    @Operation(summary = "Obtener todos los documentos")
    public ResponseEntity<List<DocumentDTO>> getAllDocuments() {
        List<Document> documents = documentUseCase.getAllDocuments();
        return ResponseEntity.ok(documentDTOMapper.modelsToDtos(documents));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un documento")
    public ResponseEntity<DocumentDTO> updateDocument(@PathVariable Long id, @RequestBody DocumentDTO documentDTO) {
        Document document = documentDTOMapper.dtoToModel(documentDTO);
        Document updatedDocument = documentUseCase.updateDocument(id, document);
        return ResponseEntity.ok(documentDTOMapper.modelToDto(updatedDocument));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un documento")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long id) {
        documentUseCase.deleteDocument(id);
        return ResponseEntity.noContent().build();
    }
}
```

## Conclusión

Lamb Financial implementa Clean Architecture para crear un sistema robusto, mantenible y escalable. La separación clara de responsabilidades entre capas facilita el desarrollo, las pruebas y la evolución del sistema a lo largo del tiempo.

Al seguir los principios y patrones descritos en esta documentación, los desarrolladores pueden contribuir al proyecto de manera efectiva, manteniendo la integridad de la arquitectura y la calidad del código.

## Licencia

Este proyecto está licenciado bajo [MIT License](LICENSE).

## Solución de Problemas Específicos del Proyecto

### Problemas Conocidos y Soluciones

#### Problema: ModuleJpaRepository y propiedad 'code'

**Síntoma**: Error al iniciar la aplicación relacionado con el método `findByCode(String)` en `ModuleJpaRepository`.

**Causa**: La entidad `ModuleEntity` no tiene una propiedad 'code', pero el repositorio intenta usar un método derivado que la referencia.

**Solución**:
1. Revisa si realmente necesitas el método `findByCode`.
2. Si es necesario, añade la propiedad 'code' a `ModuleEntity`.
3. Si no es necesario, elimina el método del repositorio.
4. Alternativa: cambia el método para usar una propiedad existente, como `findByName(String)` o `findByPath(String)`.

#### Problema: Conflictos de definición de beans

**Síntoma**: Error `ConflictingBeanDefinitionException` al iniciar la aplicación.

**Causa**: Múltiples clases con el mismo nombre en diferentes paquetes, como:
- `com.example.lambfinancial.interfaces.mapper.RoleDTOMapper` y `com.example.lambfinancial.interfaces.dto.mapper.RoleDTOMapper`
- `com.example.lambfinancial.interfaces.controller.RoleController` y `com.example.lambfinancial.interfaces.rest.controller.RoleController`

**Solución**:
1. Identifica las clases duplicadas usando `find` o explorando el proyecto.
2. Decide cuál mantener basándote en la estructura de Clean Architecture.
3. Elimina la clase duplicada y actualiza las referencias.
4. Limpia el directorio `target` para eliminar clases compiladas antiguas: `mvn clean`.

#### Problema: Propiedades JWT faltantes

**Síntoma**: Error al iniciar la aplicación relacionado con propiedades JWT no encontradas.

**Causa**: Faltan las propiedades `app.jwt.secret` y `app.jwt.expiration` en el archivo `application.yml`.

**Solución**:
1. Añade las siguientes propiedades a tu `application.yml`:
```yaml
app:
  jwt:
    secret: ${JWT_SECRET:defaultSecretKey}
    expiration: ${JWT_EXPIRATION:86400000}
```
2. Configura las variables de entorno `JWT_SECRET` y `JWT_EXPIRATION` en producción.

#### Problema: Tipo de columna LONGBLOB con PostgreSQL

**Síntoma**: Error `type "longblob" does not exist` al iniciar la aplicación.

**Causa**: La entidad `DocumentEntity` usa `@Column(columnDefinition = "LONGBLOB")` que es específico de MySQL, pero el proyecto usa PostgreSQL.

**Solución**:
1. Cambia la definición de columna a un tipo compatible con PostgreSQL:
```java
@Lob
@Basic(fetch = FetchType.LAZY)
@Column(columnDefinition = "BYTEA")
private byte[] content;
```

#### Problema: Relación Many-to-Many incompleta

**Síntoma**: Error al iniciar la aplicación relacionado con el atributo `mappedBy` en `PermissionEntity`.

**Causa**: La entidad `RoleEntity` no tiene el campo `permissions` que se referencia en `mappedBy = "permissions"` en `PermissionEntity`.

**Solución**:
1. Añade el campo faltante a `RoleEntity`:
```java
@ManyToMany
@JoinTable(
    name = "role_permission",
    joinColumns = @JoinColumn(name = "role_id"),
    inverseJoinColumns = @JoinColumn(name = "permission_id")
)
private List<PermissionEntity> permissions = new ArrayList<>();
```

#### Problema: Método de repositorio con relación inexistente

**Síntoma**: Error al iniciar la aplicación relacionado con el método `existsByUserIdAndResourceAndAction` en `PermissionJpaRepository`.

**Causa**: La consulta JPQL hace referencia a una relación `users` en `RoleEntity` que no existe.

**Solución**:
1. Reemplaza el método problemático con alternativas:
```java
boolean existsByResourceAndActionAndEnabled(String resource, String action, boolean enabled);

@Query("SELECT COUNT(p) > 0 FROM PermissionEntity p " +
       "JOIN p.roles r " +
       "WHERE r.id = :roleId AND p.resource = :resource AND p.action = :action AND p.enabled = true")
boolean existsByRoleIdAndResourceAndAction(
        @Param("roleId") Long roleId,
        @Param("resource") String resource,
        @Param("action") String action);
```
2. Actualiza los servicios que usan el método original para usar las nuevas alternativas.

## Contribución al Proyecto

### Guía para Nuevos Desarrolladores

Si eres nuevo en el proyecto, sigue estos pasos para comenzar:

1. **Configura tu entorno de desarrollo**:
   - Clona el repositorio: `git clone https://gitlab.com/iam5571735/lamb-financial.git`
   - Instala las dependencias: `mvn install`
   - Configura Keycloak y PostgreSQL según las instrucciones de la sección de Despliegue

2. **Familiarízate con la estructura del proyecto**:
   - Revisa la sección de Estructura del Proyecto
   - Examina los componentes principales: Role, Permission, Module, Menu, etc.
   - Entiende el flujo de datos entre capas

3. **Sigue las convenciones de código**:
   - Usa nombres descriptivos para clases, métodos y variables
   - Añade comentarios JavaDoc a clases y métodos públicos
   - Sigue los principios SOLID y las prácticas de Clean Architecture
   - Escribe pruebas unitarias para tu código

### Flujo de Trabajo de Desarrollo

1. **Crea una rama para tu característica o corrección**:
   ```bash
   git checkout -b feature/nombre-de-caracteristica
   ```

2. **Implementa tu cambio siguiendo Clean Architecture**:
   - Define modelos e interfaces en la capa de dominio
   - Implementa casos de uso en la capa de aplicación
   - Crea implementaciones concretas en la capa de infraestructura
   - Define DTOs y controladores en la capa de interfaces

3. **Ejecuta pruebas locales**:
   ```bash
   mvn test
   ```

4. **Envía un merge request**:
   - Describe claramente los cambios realizados
   - Menciona cualquier cambio en la base de datos o configuración
   - Referencia issues relacionados

### Mejores Prácticas para Contribuciones

1. **Mantén las capas separadas**:
   - No introduzcas dependencias de infraestructura en el dominio
   - Usa interfaces para comunicarte entre capas
   - Mantén la lógica de negocio en el dominio y casos de uso

2. **Documenta tu código**:
   - Añade comentarios JavaDoc a clases y métodos públicos
   - Actualiza el README si introduces cambios significativos
   - Documenta las decisiones de diseño importantes

3. **Escribe pruebas**:
   - Pruebas unitarias para la lógica de negocio
   - Pruebas de integración para la interacción entre componentes
   - Pruebas de API para los endpoints REST

4. **Sigue las convenciones de nomenclatura**:
   - Modelos de dominio: nombres simples (Role, User, Permission)
   - Entidades JPA: sufijo Entity (RoleEntity, UserEntity)
   - Repositorios JPA: sufijo JpaRepository (RoleJpaRepository)
   - Implementaciones de repositorio: sufijo RepositoryImpl (RoleRepositoryImpl)
   - DTOs: sufijo DTO (RoleDTO, UserDTO)
   - Mappers: sufijo Mapper o DTOMapper (RoleMapper, RoleDTOMapper)

## Recursos Adicionales

### Documentación de Referencia

- [Clean Architecture por Robert C. Martin](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)
- [Documentación de Keycloak](https://www.keycloak.org/documentation)
- [Documentación de Casbin](https://casbin.org/docs/overview)
- [Spring Boot Reference Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)

### Herramientas Recomendadas

- [Postman](https://www.postman.com/) para probar la API REST
- [IntelliJ IDEA](https://www.jetbrains.com/idea/) o [Eclipse](https://www.eclipse.org/) como IDE
- [DBeaver](https://dbeaver.io/) para gestionar la base de datos
- [Keycloak Admin Console](http://localhost:8080/admin/) para gestionar usuarios y roles
- [JWT.io](https://jwt.io/) para decodificar y verificar tokens JWT

### Comunidad y Soporte

Si tienes preguntas o problemas:

1. Revisa la sección de Problemas Conocidos y Soluciones
2. Consulta la documentación de referencia
3. Abre un issue en el repositorio
4. Contacta al equipo de desarrollo a través de los canales internos

¡Gracias por contribuir a Lamb Financial!
