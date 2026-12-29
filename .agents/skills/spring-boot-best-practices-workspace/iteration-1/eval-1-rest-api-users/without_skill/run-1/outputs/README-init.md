# Inicialización del proyecto — Ollama-web-v2 Users REST API (Spring Boot)

## 1. Script / Comandos de inicialización con Spring Initializr

### Opción A: Windows PowerShell 5.1 (`Invoke-WebRequest`)

```powershell
$params = @{
    type            = "maven-project"
    language        = "java"
    bootVersion     = "3.4.3"
    baseDir         = "ollama-web-api"
    groupId         = "com.ollamaweb"
    artifactId      = "ollama-web-api"
    name            = "ollama-web-api"
    description     = "REST API para gestión de usuarios de Ollama-web-v2"
    packageName     = "com.ollamaweb.api"
    packaging       = "jar"
    javaVersion     = "21"
    dependencies    = "web,data-jpa,validation,h2,devtools"
}

$query = ($params.GetEnumerator() | ForEach-Object { "$($_.Key)=$([uri]::EscapeDataString($_.Value))" }) -join "&"
Invoke-WebRequest -Uri "https://start.spring.io/starter.zip?$query" -OutFile "ollama-web-api.zip"
Expand-Archive -Path "ollama-web-api.zip" -DestinationPath "." -Force
Remove-Item "ollama-web-api.zip"
```

### Opción B: `curl` (Linux / macOS / Git Bash)

```bash
curl https://start.spring.io/starter.zip \
  -d type=maven-project \
  -d language=java \
  -d bootVersion=3.4.3 \
  -d baseDir=ollama-web-api \
  -d groupId=com.ollamaweb \
  -d artifactId=ollama-web-api \
  -d name=ollama-web-api \
  -d description="REST API para gestion de usuarios de Ollama-web-v2" \
  -d packageName=com.ollamaweb.api \
  -d packaging=jar \
  -d javaVersion=21 \
  -d dependencies=web,data-jpa,validation,h2,devtools \
  -o ollama-web-api.zip

unzip ollama-web-api.zip
rm ollama-web-api.zip
```

## 2. Dependencia adicional recomendada en `pom.xml`

Para hashear contraseñas con BCrypt sin activar la autenticación completa de Spring Security, añade `spring-security-crypto` al bloque `<dependencies>` de `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.security</groupId>
    <artifactId>spring-security-crypto</artifactId>
</dependency>
```

## 3. Ejecución local

```powershell
cd ollama-web-api
.\mvnw.cmd spring-boot:run
```

- **API base URL:** `http://localhost:8080/api/v1/users`
- **Consola H2:** `http://localhost:8080/h2-console`
  - **JDBC URL:** `jdbc:h2:mem:ollamawebdb`
  - **User Name:** `sa`
  - **Password:** *(vacío)*

## 4. Endpoints CRUD disponibles

| Método | Ruta | Descripción |
|--------|------|-------------|
| `POST` | `/api/v1/users` | Crear un usuario |
| `GET` | `/api/v1/users` | Listar todos los usuarios |
| `GET` | `/api/v1/users/{id}` | Obtener un usuario por ID |
| `PUT` | `/api/v1/users/{id}` | Actualizar un usuario existente |
| `DELETE` | `/api/v1/users/{id}` | Eliminar un usuario por ID |
