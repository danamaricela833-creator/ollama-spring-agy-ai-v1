# ollama-web-v1 (`ollama-spring-agy-ai-v1`)

Aplicación web con **Spring Boot 4.2.1**, **Spring AI 2.1.1** y **Ollama** sobre **Java 25**, que expone endpoints REST para interactuar con modelos de lenguaje locales o remotos.

- **Repositorio GitHub:** https://github.com/danamaricela833-creator/ollama-spring-agy-ai-v1
- **Artefacto Maven:** `com.codistack.ollama.sb:ollama-web-v1`
- **Paquete base:** `com.codistack.ollama.sb.ollama_web_v1.app`

---

## Stack tecnológico

- **Java:** JDK 25
- **Spring Boot:** 4.2.1 (`spring-boot-starter-webmvc`, `spring-boot-devtools`, `spring-boot-starter-webmvc-test`)
- **Spring AI:** 2.1.1 (`spring-ai-bom`, `spring-ai-starter-model-ollama`)
- **Build:** Maven Wrapper (`mvnw` / `mvnw.cmd`, Apache Maven 3.10.2)
- **Modelo configurado por defecto:** `qwen3.5:9b` en `src/main/resources/application.properties`

---

## Requisitos y variables de entorno

- **Java 25** instalado (para compilar y ejecutar).
- **Ollama** en ejecución para consultar los endpoints en tiempo real (las pruebas automatizadas no requieren Ollama encendido).

| Variable | Por defecto | Descripción |
| :--- | :--- | :--- |
| `OLLAMA_BASE_URL` | `http://localhost:11434` | URL base de la instancia de Ollama consumida por `spring.ai.ollama.base-url`. |

---

## Ejecución local

### Windows (PowerShell / CMD)
```powershell
.\mvnw.cmd -DskipTests spring-boot:run
```

### Linux / macOS
```bash
./mvnw -DskipTests spring-boot:run
```

La aplicación queda disponible en `http://localhost:8080`.

---

## Endpoints disponibles

### 1. `GET /api/ai/generate`
Genera una respuesta técnica en español para el prompt recibido por parámetro de consulta (`prompt`, por defecto `¿Qué es Spring AI?`).

```bash
curl "http://localhost:8080/api/ai/generate?prompt=Que+es+Spring+AI"
```

### 2. `GET /api/ai/greeting`
Genera un saludo en mandarín de cinco líneas seguido de su traducción al español para el parámetro `name` (por defecto `Maricela`).

```bash
curl "http://localhost:8080/api/ai/greeting?name=Maricela"
```

### 3. `POST /api/ai/expert`
Responde consultas de **Java y Spring Boot** con un system prompt orientado a respuestas claras y simples (`/no_think`).

- **Consume:** `text/plain`
- **Produce:** `text/plain`
- **Body:** texto plano con la pregunta del usuario

#### Ejemplo con `curl`
```bash
curl -X POST http://localhost:8080/api/ai/expert \
  -H "Content-Type: text/plain" \
  -H "Accept: text/plain" \
  -d "¿Cuál es la diferencia entre @Component y @Service en Spring Boot?"
```

#### Ejemplo con PowerShell
```powershell
Invoke-RestMethod `
  -Uri "http://localhost:8080/api/ai/expert" `
  -Method Post `
  -ContentType "text/plain; charset=utf-8" `
  -Body "¿Cuál es la diferencia entre @Component y @Service en Spring Boot?"
```

---

## Pruebas automatizadas

Las pruebas corren con JUnit 5, Mockito y `@WebMvcTest` sin necesidad de tener Ollama en ejecución.

### Comandos
```powershell
# Windows (PowerShell / CMD)
.\mvnw.cmd clean test
```

```bash
# Linux / macOS
./mvnw clean test
```

### Cobertura actual (**9 pruebas**)
- `OllamaWebV1ApplicationTests`: **1 prueba** (carga del contexto de Spring Boot).
- `AiServiceImplTest`: **3 pruebas** unitarias (`generate`, `greeting`, `askJavaSpringExpert`).
- `AiControllerTest`: **5 pruebas** web slice (`GET /api/ai/generate` por defecto y personalizado, `GET /api/ai/greeting` por defecto y personalizado, `POST /api/ai/expert` con `text/plain`).
