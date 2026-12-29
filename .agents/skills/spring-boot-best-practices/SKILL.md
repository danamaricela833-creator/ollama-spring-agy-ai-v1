---
name: spring-boot-best-practices
description: Genera y extiende proyectos Spring Boot (APIs REST básicas y monolitos Spring Web con Thymeleaf + Tailwind CSS) con arquitectura en capas (controllers, services, repositories, models, dto, mappers), DTOs basados en Java record, mappers explícitos, application.properties, Java 25, Spring Boot 4.1.0+ y Maven Wrapper vía https://start.spring.io/. Activar SIEMPRE cuando el usuario pida crear una API básica en Spring Boot, inicializar un proyecto Spring Boot, crear o extender un monolito o interfaz web con Spring Web, o crear, agregar o modificar cualquier entity (model), repository, service, controller, dto o mapper de Spring.
---

# Spring Boot Best Practices (Java 25 / Spring Boot 4.1.0+)

Estándar de arquitectura, inicialización y desarrollo para proyectos Spring Boot (APIs REST y monolitos Spring Web con Thymeleaf + Tailwind CSS).

## Cuándo leer los archivos de referencia

- **Al implementar o modificar capas Java** (`models`, `repositories`, `dto`, `mappers`, `services`, `controllers`) o `application.properties`: lee `references/architecture-examples.md`.
- **Al construir o extender vistas web / monolitos** con Thymeleaf y Tailwind CSS: lee `references/thymeleaf-tailwind-layout.md`.

---

## 1. Inicialización del proyecto

Siempre inicializa proyectos nuevos con el generador oficial **Spring Initializr** (`https://start.spring.io/`, endpoint `starter.zip`) en lugar de redactar el `pom.xml` o la estructura base manualmente. Esto garantiza compatibilidad exacta de dependencias gestionadas, plugins de Maven y Maven Wrapper oficial.

### Paso 1: Verificar última versión GA de Spring Boot >= 4.1.0

Antes de descargar el proyecto, consulta la versión estable más reciente (GA, **sin** `-SNAPSHOT`, `-M*` ni `-RC*`) que sea `>= 4.1.0` en:
- `https://start.spring.io/metadata/client` (campo `bootVersion.values` / `bootVersion.default`)
- o `https://spring.io/projects/spring-boot`

Usa esa versión GA exacta en el parámetro `bootVersion`.

### Paso 2: Parámetros obligatorios de Spring Initializr

| Parámetro | Valor obligatorio |
| :--- | :--- |
| `type` | `maven-project` |
| `language` | `java` |
| `bootVersion` | Última versión estable (GA, sin `-SNAPSHOT`) `>= 4.1.0` |
| `javaVersion` | `25` |
| `packaging` | `jar` |
| `groupId` | `com.codistack.ollama.sb` |
| `artifactId` | Exactamente igual al nombre del directorio raíz del workspace actual (`{workspaceDirName}`) |
| `name` | Exactamente igual al nombre del directorio raíz del workspace actual (`{workspaceDirName}`) |
| `packageName` | `com.codistack.ollama.sb.{artifactIdSanitizado}.app` (reemplazar guiones `-` por `_` y normalizar a minúsculas si aplica para cumplir la sintaxis de paquetes Java) |
| `dependencies` | API REST: `web,validation,data-jpa,h2,devtools,actuator`<br>Monolito / Web UI: `web,validation,data-jpa,h2,devtools,actuator,thymeleaf` |

Ejemplo de descarga (ajusta `bootVersion`, `{workspaceDirName}` y `{artifactIdSanitizado}`):

```bash
# macOS / Linux
curl -G https://start.spring.io/starter.zip \
  -d type=maven-project \
  -d language=java \
  -d bootVersion=4.1.0 \
  -d javaVersion=25 \
  -d packaging=jar \
  -d groupId=com.codistack.ollama.sb \
  -d artifactId=mi-proyecto \
  -d name=mi-proyecto \
  -d packageName=com.codistack.ollama.sb.mi_proyecto.app \
  -d dependencies=web,validation,data-jpa,h2,devtools,actuator \
  -o starter.zip
```

```powershell
# Windows PowerShell 5.1
$uri = "https://start.spring.io/starter.zip?type=maven-project&language=java&bootVersion=4.1.0&javaVersion=25&packaging=jar&groupId=com.codistack.ollama.sb&artifactId=mi-proyecto&name=mi-proyecto&packageName=com.codistack.ollama.sb.mi_proyecto.app&dependencies=web,validation,data-jpa,h2,devtools,actuator"
Invoke-WebRequest -Uri $uri -OutFile starter.zip
Expand-Archive -Path starter.zip -DestinationPath . -Force
Remove-Item starter.zip
```

### Paso 3: Verificar Maven Wrapper en la raíz

Al descomprimir (o al trabajar sobre un proyecto existente), verifica siempre que existan en la raíz del proyecto:
- Carpeta `.mvn/` (con `.mvn/wrapper/maven-wrapper.properties`)
- `./mvnw`
- `./mvnw.cmd`

Si alguno falta (por ejemplo, por omitir archivos ocultos al extraer), regénéralos con `mvn wrapper:wrapper` o vuelve a extraerlos del `starter.zip` oficial. En Linux/macOS asegúrate de dar permisos de ejecución (`chmod +x mvnw`).

---

## 2. Configuración (`application.properties`)

- Usa **siempre** `src/main/resources/application.properties`.
- **Nunca** utilices `application.yml` ni `application.yaml`. Si al generar o revisar existe algún archivo `.yml`/`.yaml`, conviértelo a `.properties` y elimínalo para mantener una única fuente de configuración.
- Incluye la configuración base de desarrollo para H2 en memoria:

```properties
spring.application.name={workspaceDirName}

# Base de datos H2 en memoria (desarrollo)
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

## 3. Arquitectura en capas

Organiza todo el código de aplicación bajo el paquete base `com.codistack.ollama.sb.{artifactIdSanitizado}.app` usando estos **6 paquetes explícitos**:

```text
com.codistack.ollama.sb.{artifactIdSanitizado}.app/
├── controllers/    # @RestController / @Controller (solo capa HTTP / MVC)
├── services/       # @Service (lógica de negocio, transacciones, orquestación)
├── repositories/   # Interfaces que extienden JpaRepository<Entity, ID>
├── models/         # Entidades JPA (@Entity, @Table)
├── dto/            # Java records (request y response unificados)
└── mappers/        # @Component explícitos (entityToDto / dtoToEntity)
```

Consulta `references/architecture-examples.md` para plantillas completas en Java 25 / Spring Boot 4.

### Reglas por capa

1. **`models` (Entidades JPA)**
   - Clases anotadas con `@Entity` y `@Table(name = "...")` usando `jakarta.persistence.*`.
   - Incluye validaciones Jakarta (`jakarta.validation.constraints.*`) donde corresponda y campos de auditoría (`createdAt`, `updatedAt` con `@PrePersist` / `@PreUpdate`) cuando el dominio lo requiera.
   - Mantén un constructor sin argumentos (`protected` o `public`) requerido por JPA y evita depender de Lombok si no está instalado en el proyecto.

2. **`repositories` (Persistencia)**
   - Declara **únicamente interfaces** que extiendan `JpaRepository<Entity, ID>`.
   - Mantén solo firmas de consultas derivadas o `@Query` cohesivas; nunca pongas lógica de negocio aquí.

3. **`dto` (Contratos de entrada y salida)**
   - Declara **todos los DTOs como Java `record`** (nunca `class`), aprovechando inmutabilidad y concisión nativa de Java 25.
   - Usa **el mismo DTO para request y response** del recurso (ej. `ProductDto`, `UserDto`), con las anotaciones de validación Jakarta necesarias sobre los componentes del `record`.
   - **Excluye siempre** campos sensibles y de auditoría de cualquier DTO para prevenir filtraciones de datos o sobrescritura indebida:
     - `password`
     - `created_at`, `updated_at`, `create_at`, `update_at`
     - `createdAt`, `updatedAt`, `createAt`, `updateAt`

4. **`mappers` (Conversión explícita)**
   - Crea clases explícitas anotadas con `@Component` (sin magia oculta ni mapeo implícito en controladores).
   - Implementa al menos los métodos explícitos:
     - `entityToDto(Entity entity)` -> convierte `entity -> dto`
     - `dtoToEntity(Dto dto)` -> convierte `dto -> entity`
   - Para actualizaciones (`PUT`/`PATCH`), puedes incluir además un método `updateEntityFromDto(Dto dto, Entity entity)` que copie los campos editables preservando `id`, campos sensibles y auditoría.

5. **`services` (Lógica de negocio)**
   - Clases anotadas con `@Service` con **inyección por constructor** (campos `private final`, sin `@Autowired` en campos).
   - Concentra la lógica de negocio, validaciones de dominio, demarcación transaccional (`@Transactional` en escrituras, `@Transactional(readOnly = true)` en lecturas) y orquestación de repositorios.
   - Delega explícitamente en el `mapper` para convertir entre entidades y DTOs.
   - **Nunca devuelvas entidades JPA al controlador**: el contrato público del servicio entra y sale con DTOs (o `void` / tipos primitivos).

6. **`controllers` (Capa Web / REST)**
   - Usa `@RestController` para APIs REST y `@Controller` para vistas MVC Thymeleaf.
   - Expone únicamente endpoints REST o rutas MVC; no accedas a repositorios ni a entidades desde el controlador.
   - Valida el payload de entrada con `@Valid`.
   - Delega la operación en `services` y devuelve `ResponseEntity<Dto>` / `ResponseEntity<List<Dto>>` / `ResponseEntity<Void>` (en APIs REST) o nombres de vista con DTOs cargados en `Model` (en monolitos MVC).

---

## 4. UI / Monolitos Spring Web (Thymeleaf + Tailwind CSS)

Cuando el proyecto sea un monolito o interfaz web con Spring Web:

- Agrega `thymeleaf` a las dependencias del proyecto.
- Construye vistas con **Thymeleaf + Tailwind CSS** usando HTML semántico estricto: `<header>`, `<nav>`, `<main>` y `<footer>`.
- Usa un layout reutilizable con `header`, `navbar`, contenido principal centrado (`max-w-* mx-auto`) y `footer`.
- Mantén siempre esta estructura en `src/main/resources/templates/`:

```text
src/main/resources/templates/
├── layouts/
│   └── base.html          # Layout principal reutilizable (head, Tailwind, header, main max-w-* mx-auto, footer)
├── fragments/
│   ├── header.html        # <header> + <nav> reutilizable
│   └── footer.html        # <footer> reutilizable
└── <dominio>/             # Subcarpetas por dominio (ej. products/list.html, products/form.html)
```

Lee `references/thymeleaf-tailwind-layout.md` para obtener las plantillas completas y el patrón de integración con `@Controller`.

---

## 5. Ejecución local y verificación

Usa siempre el **Maven Wrapper** del proyecto para asegurar reproducibilidad con la versión de Maven esperada:

- **Arrancar localmente (sin correr tests)**:
  - Linux / macOS: `./mvnw -DskipTests spring-boot:run`
  - Windows PowerShell / CMD: `.\mvnw.cmd -DskipTests spring-boot:run`
- **Compilar y ejecutar pruebas**:
  - Linux / macOS: `./mvnw test`
  - Windows PowerShell / CMD: `.\mvnw.cmd test`

Antes de dar una tarea por terminada, verifica que el proyecto compile y que las pruebas pasen con el Maven Wrapper, además de confirmar que:
1. No existen archivos `.yml`/`.yaml` de configuración de Spring.
2. Ningún DTO es `class` ni expone `password` o campos de auditoría (`createdAt`/`updatedAt`/`createAt`/`updateAt` y variantes `snake_case`).
3. Ningún controlador inyecta repositorios ni retorna entidades JPA directamente.
4. Existen `.mvn/`, `mvnw` y `mvnw.cmd` en la raíz del proyecto.
