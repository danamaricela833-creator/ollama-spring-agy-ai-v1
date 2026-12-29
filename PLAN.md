# Plan — Fase 1 (Base funcional mínima con Spring Boot + Spring AI Ollama)

## Inspección inicial
- **Paquete base:** `com.codistack.ollama.sb.ollama_web_v1.app` (`OllamaWebV1Application`)
- **Java:** `25`
- **Spring Boot:** `4.2.1`
- **Spring AI:** `2.1.1` (versión GA oficial de `start.spring.io` para Spring Boot `4.2.1`) vía `spring-ai-bom`
- **Dependencias en `pom.xml`:**
  - `spring-boot-starter-webmvc` (presente)
  - `spring-boot-devtools` (presente)
  - `spring-boot-starter-webmvc-test` (presente)
  - `spring-ai-starter-model-ollama` (agregada para Fase 1)
  - `spring-boot-starter-data-jpa` y `h2` (ausentes — no requeridas en Fase 1)

## Checklist de ejecución
- [x] Agregar `spring-ai.version=2.1.1`, `spring-ai-bom` y `spring-ai-starter-model-ollama` en `pom.xml`.
- [x] Verificar los prefijos exactos de propiedades de Ollama en los metadatos de Spring AI `2.1.1` (`spring.ai.ollama.chat.*`) y configurar `src/main/resources/application.properties` (sin sección H2 al no estar JPA/H2 en `pom.xml`).
- [x] Implementar capa de servicio en `com.codistack.ollama.sb.ollama_web_v1.app.service`: `AiService` y `AiServiceImpl`.
- [x] Implementar capa controlador en `com.codistack.ollama.sb.ollama_web_v1.app.controller`: `AiController` (`GET /api/ai/generate` y `GET /api/ai/greeting`).
- [x] Implementar pruebas unitarias sin Ollama encendido: `AiServiceImplTest` y `AiControllerTest`.
- [x] Ejecutar `.\mvnw.cmd test` — resultado: **Tests run: 7, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS**.
- [x] Actualizar `AGENTS.md` con la nueva dependencia de Spring AI, variable `OLLAMA_BASE_URL` y estructura de Fase 1.
