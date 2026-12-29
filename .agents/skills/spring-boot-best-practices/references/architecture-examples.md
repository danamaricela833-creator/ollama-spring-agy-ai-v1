# Architecture Examples — Java 25 / Spring Boot 4

Plantillas completas de referencia para implementar un módulo en capas bajo el paquete base `com.codistack.ollama.sb.{artifactIdSanitizado}.app`.

En este ejemplo se usa el recurso `UserAccount` para ilustrar explícitamente cómo conservar `password` y campos de auditoría en la entidad JPA mientras se excluyen por completo del DTO `record` y del contrato expuesto.

---

## 1. `src/main/resources/application.properties`

```properties
spring.application.name=mi-proyecto

# H2 en memoria (desarrollo)
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# Consola H2
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# JPA / Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false
```

---

## 2. Entidad JPA (`models/UserAccount.java`)

```java
package com.codistack.ollama.sb.mi_proyecto.app.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

@Entity
@Table(name = "user_accounts")
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 120)
    @Column(nullable = false, length = 120)
    private String fullName;

    @NotBlank
    @Email
    @Size(max = 180)
    @Column(nullable = false, unique = true, length = 180)
    private String email;

    @NotBlank
    @Size(max = 60)
    @Column(nullable = false, length = 60)
    private String role;

    // Campo sensible: permanece únicamente en la entidad/persistencia, nunca en el DTO
    @Column(length = 255)
    private String password;

    // Campos de auditoría: nunca se exponen en el DTO
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected UserAccount() {
        // Constructor sin argumentos requerido por JPA
    }

    public UserAccount(String fullName, String email, String role) {
        this.fullName = fullName;
        this.email = email;
        this.role = role;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
```

---

## 3. Repositorio (`repositories/UserAccountRepository.java`)

Únicamente una interfaz que extiende `JpaRepository<Entity, ID>`:

```java
package com.codistack.ollama.sb.mi_proyecto.app.repositories;

import com.codistack.ollama.sb.mi_proyecto.app.models.UserAccount;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    Optional<UserAccount> findByEmail(String email);

    boolean existsByEmail(String email);
}
```

---

## 4. DTO como Java `record` (`dto/UserAccountDto.java`)

- Siempre `record` (nunca `class`).
- Mismo DTO para request y response.
- Excluye `password`, `created_at`, `updated_at`, `create_at`, `update_at`, `createdAt`, `updatedAt`, `createAt`, `updateAt`.

```java
package com.codistack.ollama.sb.mi_proyecto.app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserAccountDto(
        Long id,
        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(max = 120, message = "El nombre completo no puede superar 120 caracteres")
        String fullName,
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo debe tener un formato válido")
        @Size(max = 180, message = "El correo no puede superar 180 caracteres")
        String email,
        @NotBlank(message = "El rol es obligatorio")
        @Size(max = 60, message = "El rol no puede superar 60 caracteres")
        String role
) {
}
```

---

## 5. Mapper explícito (`mappers/UserAccountMapper.java`)

```java
package com.codistack.ollama.sb.mi_proyecto.app.mappers;

import com.codistack.ollama.sb.mi_proyecto.app.dto.UserAccountDto;
import com.codistack.ollama.sb.mi_proyecto.app.models.UserAccount;
import org.springframework.stereotype.Component;

@Component
public class UserAccountMapper {

    public UserAccountDto entityToDto(UserAccount entity) {
        if (entity == null) {
            return null;
        }
        return new UserAccountDto(
                entity.getId(),
                entity.getFullName(),
                entity.getEmail(),
                entity.getRole()
        );
    }

    public UserAccount dtoToEntity(UserAccountDto dto) {
        if (dto == null) {
            return null;
        }
        UserAccount entity = new UserAccount(
                dto.fullName(),
                dto.email(),
                dto.role()
        );
        entity.setId(dto.id());
        return entity;
    }

    public void updateEntityFromDto(UserAccountDto dto, UserAccount entity) {
        entity.setFullName(dto.fullName());
        entity.setEmail(dto.email());
        entity.setRole(dto.role());
    }
}
```

---

## 6. Servicio (`services/UserAccountService.java`)

- `@Service` con inyección por constructor.
- Demarcación transaccional (`@Transactional`).
- Delegación explícita en el mapper; **nunca devuelve entidades**.

```java
package com.codistack.ollama.sb.mi_proyecto.app.services;

import com.codistack.ollama.sb.mi_proyecto.app.dto.UserAccountDto;
import com.codistack.ollama.sb.mi_proyecto.app.mappers.UserAccountMapper;
import com.codistack.ollama.sb.mi_proyecto.app.models.UserAccount;
import com.codistack.ollama.sb.mi_proyecto.app.repositories.UserAccountRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class UserAccountService {

    private final UserAccountRepository repository;
    private final UserAccountMapper mapper;

    public UserAccountService(UserAccountRepository repository, UserAccountMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<UserAccountDto> findAll() {
        return repository.findAll().stream()
                .map(mapper::entityToDto)
                .toList();
    }

    public UserAccountDto findById(Long id) {
        UserAccount entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado con id: " + id));
        return mapper.entityToDto(entity);
    }

    @Transactional
    public UserAccountDto create(UserAccountDto dto) {
        if (repository.existsByEmail(dto.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ya existe un usuario registrado con el correo: " + dto.email());
        }
        UserAccount entity = mapper.dtoToEntity(dto);
        entity.setId(null);
        UserAccount saved = repository.save(entity);
        return mapper.entityToDto(saved);
    }

    @Transactional
    public UserAccountDto update(Long id, UserAccountDto dto) {
        UserAccount existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado con id: " + id));
        mapper.updateEntityFromDto(dto, existing);
        UserAccount saved = repository.save(existing);
        return mapper.entityToDto(saved);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Usuario no encontrado con id: " + id);
        }
        repository.deleteById(id);
    }
}
```

---

## 7. Controlador REST (`controllers/UserAccountController.java`)

- `@RestController` con inyección por constructor.
- Valida entradas con `@Valid`.
- Delega exclusivamente en `services` y devuelve `ResponseEntity` con DTOs.

```java
package com.codistack.ollama.sb.mi_proyecto.app.controllers;

import com.codistack.ollama.sb.mi_proyecto.app.dto.UserAccountDto;
import com.codistack.ollama.sb.mi_proyecto.app.services.UserAccountService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/users")
public class UserAccountController {

    private final UserAccountService service;

    public UserAccountController(UserAccountService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<UserAccountDto>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserAccountDto> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<UserAccountDto> create(@Valid @RequestBody UserAccountDto dto) {
        UserAccountDto created = service.create(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserAccountDto> update(
            @PathVariable Long id,
            @Valid @RequestBody UserAccountDto dto
    ) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
```
