# AGENTS.md — Ollama-web-v2

Guía operativa para agentes de IA que trabajen en este repositorio. Mantén este documento actualizado a medida que el proyecto evolucione.

---

## 1. Regla obligatoria de planificación (`PLAN.md`)

Siempre que elabores o actualices un plan de trabajo o implementación:

1. **Guárdalo en la raíz del repositorio** en el archivo `PLAN.md` (no lo dejes únicamente en directorios internos o temporales de la herramienta).
2. **Muéstralo también directamente en el chat** al usuario para que pueda revisarlo sin tener que abrir el archivo aparte.
3. **Mantén el checklist actualizado** conforme avances (`[ ]` pendiente, `[x]` completado).
4. **Pide confirmación antes de ejecutar** cuando el plan implique decisiones de arquitectura, elección de stack o cambios destructivos/irreversibles.

---

## 2. Estado y estructura del repositorio

- **Workspace:** `Ollama-web-v2`
- **Repositorio GitHub:** `https://github.com/danamaricela833-creator/ollama-spring-agy-ai-v1` (rama `main`)
- **Aplicación Maven:** `com.codistack.ollama.sb:ollama-web-v1` (Spring Boot `4.2.1`, Spring AI `2.1.1`, Java `25`, Maven Wrapper)
- **Paquete base:** `com.codistack.ollama.sb.ollama_web_v1.app`
- **Endpoints activos (`AiController`):**
  - `GET /api/ai/generate` (`prompt`)
  - `GET /api/ai/greeting` (`name`)
  - `POST /api/ai/expert` (consume y produce `text/plain`, consulta al experto en Java y Spring Boot mediante `AiService.askJavaSpringExpert`)
- **Pruebas automatizadas:** **9 pruebas** sin depender de Ollama encendido (`OllamaWebV1ApplicationTests`: 1, `AiServiceImplTest`: 3, `AiControllerTest`: 5).
- **Estado:** Fase 1 implementada y ampliada con `POST /api/ai/expert`, documentación en `README.md` y repositorio publicado en GitHub en la rama `main`.

### Estructura del repositorio

```text
Ollama-web-v2/
├── AGENTS.md                                      # Instrucciones, skills disponibles y reglas de activación
├── README.md                                      # Documentación de uso, endpoints (curl/PowerShell) y pruebas
├── PLAN.md                                        # Plan activo en la raíz del proyecto
├── pom.xml                                        # Proyecto Maven (Spring Boot 4.2.1, Spring AI 2.1.1, Java 25, webmvc + ollama + devtools)
├── mvnw / mvnw.cmd                                # Maven Wrapper (Linux/macOS y Windows)
├── .mvn/wrapper/maven-wrapper.properties          # Configuración Maven Wrapper (Maven 3.10.2)
├── .gitignore / .gitattributes                    # Reglas base generadas por Spring Initializr
├── HELP.md                                        # Referencia generada por Spring Initializr
├── skills-lock.json                               # Lockfile de skills externas instaladas
├── src/
│   ├── main/
│   │   ├── java/com/codistack/ollama/sb/ollama_web_v1/app/
│   │   │   ├── OllamaWebV1Application.java        # Clase principal @SpringBootApplication
│   │   │   ├── controller/                        # Controladores Fase 1 (AiController)
│   │   │   ├── service/                           # Servicios Fase 1 (AiService, AiServiceImpl)
│   │   │   ├── controllers/                       # Paquete base en capas (vacío)
│   │   │   ├── services/                          # Paquete base en capas (vacío)
│   │   │   ├── repositories/                      # Repositorios JPA (cuando aplique)
│   │   │   ├── models/                            # Entidades de dominio / JPA
│   │   │   ├── dto/                               # Java records (request/response)
│   │   │   └── mappers/                           # Mappers @Component explícitos
│   │   └── resources/
│   │       ├── application.properties             # Configuración única de Spring + Spring AI Ollama (sin .yml/.yaml)
│   │       ├── static/                            # Recursos estáticos web
│   │       └── templates/                         # Plantillas web (Thymeleaf cuando aplique)
│   └── test/
│       └── java/com/codistack/ollama/sb/ollama_web_v1/app/
│           ├── OllamaWebV1ApplicationTests.java   # Test de carga del contexto Spring Boot (1 prueba)
│           ├── controller/AiControllerTest.java   # Pruebas @WebMvcTest de AiController (5 pruebas)
│           └── service/AiServiceImplTest.java     # Pruebas unitarias JUnit 5 + Mockito de AiServiceImpl (3 pruebas)
├── .agents/
│   └── skills/
│       ├── spring-boot-best-practices/
│       │   ├── SKILL.md                           # Estándar Spring Boot 4.1.0+ / Java 25 / Thymeleaf + Tailwind
│       │   ├── references/
│       │   │   ├── architecture-examples.md       # Plantillas completas de capas Java 25 / Spring Boot 4
│       │   │   └── thymeleaf-tailwind-layout.md   # Plantillas base.html, header.html, footer.html y vistas
│       │   └── evals/
│       │       └── evals.json                     # Casos de evaluación (API REST + monolito Thymeleaf)
│       ├── spring-boot-best-practices-workspace/
│       │   └── iteration-1/
│       │       ├── eval-1-rest-api-users/         # Corridas with_skill vs without_skill y grading.json
│       │       ├── eval-2-thymeleaf-monolith-products/
│       │       ├── benchmark.json                 # Métricas agregadas de benchmark
│       │       ├── benchmark.md                   # Resumen legible del benchmark
│       │       └── review.html                    # Visor estático generado con generate_review.py
│       ├── skill-creator/
│       │   ├── SKILL.md                           # Creación, evaluación y optimización de skills
│       │   ├── agents/
│       │   ├── assets/
│       │   ├── eval-viewer/
│       │   ├── references/
│       │   └── scripts/
│       ├── supabase/
│       │   ├── SKILL.md                           # Integración y diagnóstico de productos Supabase
│       │   ├── assets/
│       │   ├── references/
│       │   └── CHANGELOG.md
│       └── supabase-postgres-best-practices/
│           ├── SKILL.md                           # Buenas prácticas y optimización de PostgreSQL
│           ├── references/
│           └── CHANGELOG.md
├── .claude/
│   └── skills/
│       └── skill-creator                          # Junction hacia .agents/skills/skill-creator
└── Nueva carpeta/                                 # Carpeta vacía existente (no eliminar sin confirmar)
```

### Manejo de skills
- `.agents/skills/` es la fuente principal de todas las skills del proyecto y `skills-lock.json` registra las instaladas desde repositorios externos (`anthropics/skills`, `supabase/agent-skills`).
- `.claude/skills/skill-creator` es un junction de Windows hacia `.agents/skills/skill-creator`; evita duplicar archivos o romper el enlace al modificar skills.

---

## 3. Available skills

- **`spring-boot-best-practices`** (`.agents/skills/spring-boot-best-practices/SKILL.md`): genera y extiende proyectos Spring Boot (APIs REST básicas y monolitos Spring Web con Thymeleaf + Tailwind CSS) con arquitectura en capas (`controllers`, `services`, `repositories`, `models`, `dto`, `mappers`), DTOs basados en Java `record`, mappers explícitos, `application.properties`, Java 25, Spring Boot 4.1.0+ y Maven Wrapper vía `https://start.spring.io/`. Incluye referencias en `.agents/skills/spring-boot-best-practices/references/` (`architecture-examples.md` y `thymeleaf-tailwind-layout.md`).
- **`skill-creator`** (`.agents/skills/skill-creator/SKILL.md`): guía para crear nuevas skills desde cero, editar o mejorar skills existentes, diseñar y ejecutar evaluaciones (`evals`) con benchmarks comparativos y optimizar descripciones de activación.
- **`supabase`** (`.agents/skills/supabase/SKILL.md`): integración, configuración, seguridad y resolución de incidencias en productos y herramientas de Supabase (Database, Auth, Edge Functions, Realtime, Storage, Vectors, Cron, Queues, SDKs/SSR, CLI, servidor MCP, RLS y logs).
- **`supabase-postgres-best-practices`** (`.agents/skills/supabase-postgres-best-practices/SKILL.md`): buenas prácticas de diseño de esquemas, migraciones, políticas RLS, índices, triggers, funciones SQL, `pgvector`, `pg_cron` y optimización/diagnóstico de rendimiento en PostgreSQL.

---

## 4. Skill trigger rules

> **Regla obligatoria:** Antes de ejecutar cualquier tarea que coincida con alguna de las reglas siguientes, el agente **DEBE leer primero el archivo `SKILL.md` correspondiente** (y las referencias indicadas cuando aplique) antes de diseñar, generar o modificar código.

- **`spring-boot-best-practices`** (`.agents/skills/spring-boot-best-practices/SKILL.md`):
  1. El usuario pide crear una API REST básica en `Spring Boot` o inicializar un proyecto nuevo desde `start.spring.io`.
  2. El usuario pide crear o extender un monolito o interfaz web con `Spring Web` (Thymeleaf + Tailwind CSS).
  3. El usuario pide crear, agregar o modificar cualquier `entity` (`model`), `repository`, `service`, `controller`, `dto` o `mapper` de Spring.
  - *Referencias asociadas*: leer `.agents/skills/spring-boot-best-practices/references/architecture-examples.md` al implementar capas Java y `.agents/skills/spring-boot-best-practices/references/thymeleaf-tailwind-layout.md` al construir vistas web Thymeleaf + Tailwind.

- **`skill-creator`** (`.agents/skills/skill-creator/SKILL.md`):
  - Al crear una skill nueva desde cero, editar u optimizar una skill existente, generar `evals` o medir el rendimiento/activación de una skill.

- **`supabase`** (`.agents/skills/supabase/SKILL.md`):
  - Al trabajar con cualquier producto o integración de Supabase (Auth, Database, Storage, Edge Functions, Realtime, CLI, servidor MCP, RLS o depuración de logs/errores).

- **`supabase-postgres-best-practices`** (`.agents/skills/supabase-postgres-best-practices/SKILL.md`):
  - Antes de escribir o modificar cualquier objeto en PostgreSQL (tablas, columnas, migraciones, políticas RLS, índices, triggers, funciones SQL, `pgvector`, `pg_cron` o diagnóstico de consultas lentas/bloqueos).

---

## 5. Comunicación e idioma

- Responde en **español** de forma clara y concisa (salvo que el usuario pida otro idioma).
- Si falta información clave (requisitos, alcance o decisiones de arquitectura no definidas en las skills), pregunta antes de hacer suposiciones.
- Al reportar cambios, indica exactamente qué archivos se crearon o modificaron y qué verificaciones se ejecutaron.

---

## 6. Entorno y convenciones técnicas

### Entorno local
- **Sistema operativo:** Windows (el shell por defecto puede ser Windows PowerShell 5.1).
- Evita comandos o sintaxis exclusivas de bash/POSIX cuando ejecutes scripts en PowerShell 5.1 (por ejemplo, no asumas `&&`, `rm -rf` o `grep` nativos).
- Procura que los scripts del proyecto sean portables (multiplataforma cuando sea posible).

### Buenas prácticas de desarrollo
- **Cambios pequeños y enfocados:** evita refactorizaciones no solicitadas.
- **Verificación obligatoria:** cuando existan linter, typecheck, tests o build, ejecútalos después de tus cambios y reporta cualquier fallo sin ocultarlo.
- **Seguridad y configuración:**
  - Nunca subas secretos, tokens ni archivos `.env` con credenciales al repositorio.
  - Usa variables de entorno para configuración externa (por ejemplo, URL de la instancia de Ollama como `OLLAMA_BASE_URL` en lugar de hardcodear hosts/puertos).
  - Documenta cualquier variable de entorno nueva en `.env.example` cuando exista.
- **Control de versiones (cuando se inicialice Git):**
  - Crea un `.gitignore` adecuado al stack antes del primer commit.
  - Mantén commits claros, atómicos y descriptivos.

---

## 7. Stack, arquitectura y comandos

### Stack tecnológico
- **Lenguaje / Runtime:** Java JDK `25`
- **Framework Backend / Web:** Spring Boot `4.2.1` (`spring-boot-starter-webmvc`, `spring-boot-devtools`, `spring-boot-starter-webmvc-test`)
- **Integración IA:** Spring AI `2.1.1` (`spring-ai-bom`, `spring-ai-starter-model-ollama`)
- **Build tool:** Maven vía Maven Wrapper (`mvnw` / `mvnw.cmd`, Apache Maven `3.10.2`)
- **Identificadores Maven:** `groupId=com.codistack.ollama.sb`, `artifactId=ollama-web-v1`, `name=ollama-web-v1`, `packaging=jar`
- **Paquete base:** `com.codistack.ollama.sb.ollama_web_v1.app`
- **Configuración:** `src/main/resources/application.properties` (nunca `.yml`/`.yaml`)
- **Arquitectura en capas:** `controllers`, `services`, `repositories`, `models`, `dto`, `mappers` (ver `.agents/skills/spring-boot-best-practices/SKILL.md`)

### Comandos principales
```powershell
# Arranque local (Windows PowerShell / CMD)
.\mvnw.cmd -DskipTests spring-boot:run

# Pruebas
.\mvnw.cmd test

# Empaquetado JAR
.\mvnw.cmd clean package
```

```bash
# Linux / macOS
./mvnw -DskipTests spring-boot:run
./mvnw test
```

### Variables de entorno
- `OLLAMA_BASE_URL` (opcional, por defecto `http://localhost:11434`): URL base del servidor local o remoto de Ollama consumido por `spring.ai.ollama.base-url`.

---

## 8. Mantenimiento de este archivo

Actualiza `AGENTS.md` cada vez que cambie alguno de estos elementos:
- Ecosistema de skills en `.agents/skills/` o sus reglas de activación.
- Stack tecnológico, dependencias clave o gestor de paquetes.
- Comandos de build, lint, formato o pruebas.
- Estructura de carpetas o convenciones de arquitectura.
- Flujos de trabajo o reglas explícitas del usuario.
