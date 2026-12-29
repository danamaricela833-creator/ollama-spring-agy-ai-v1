# Inicialización del proyecto Spring Boot — `Ollama-web-v2`

Guía de inicialización del proyecto mediante **Spring Initializr** (`https://start.spring.io/`) siguiendo el estándar **Java 25**, **Spring Boot 4.1.0+ (GA)** y **Maven Wrapper**.

---

## Parámetros del proyecto

| Parámetro | Valor |
| :--- | :--- |
| `type` | `maven-project` |
| `language` | `java` |
| `bootVersion` | Última versión estable GA `>= 4.1.0` (sin `-SNAPSHOT`, `-M*` ni `-RC*`) |
| `javaVersion` | `25` |
| `packaging` | `jar` |
| `groupId` | `com.codistack.ollama.sb` |
| `artifactId` | `Ollama-web-v2` |
| `name` | `Ollama-web-v2` |
| `packageName` | `com.codistack.ollama.sb.ollama_web_v2.app` |
| `dependencies` | `web,validation,data-jpa,h2,devtools,actuator` |

---

## Paso 1: Verificar la última versión estable (GA) de Spring Boot >= 4.1.0

Antes de descargar el proyecto, consulta la versión GA más reciente `>= 4.1.0` (sin sufijos `-SNAPSHOT`, `-M*` ni `-RC*`) desde el metadata oficial de Spring Initializr (`https://start.spring.io/metadata/client`) o desde `https://spring.io/projects/spring-boot`.

### Windows PowerShell 5.1

```powershell
$metadata = Invoke-RestMethod -Uri "https://start.spring.io/metadata/client"
$gaVersions = $metadata.bootVersion.values | Where-Object {
    $_.id -match '^\d+\.\d+\.\d+$' -and ([version]$_.id -ge [version]'4.1.0')
}
$bootVersion = ($gaVersions | Select-Object -First 1).id
if (-not $bootVersion) { $bootVersion = "4.1.0" }
Write-Host "Versión GA seleccionada: $bootVersion"
```

### macOS / Linux (bash + curl + jq)

```bash
BOOT_VERSION=$(curl -fsSL https://start.spring.io/metadata/client \
  | jq -r '.bootVersion.values[].id' \
  | grep -E '^[0-9]+\.[0-9]+\.[0-9]+$' \
  | awk -F. '$1 > 4 || ($1 == 4 && $2 >= 1)' \
  | head -n 1)
BOOT_VERSION="${BOOT_VERSION:-4.1.0}"
echo "Versión GA seleccionada: $BOOT_VERSION"
```

---

## Paso 2: Descargar y extraer el proyecto desde Spring Initializr (`starter.zip`)

### Windows PowerShell 5.1

```powershell
$bootVersion = "4.1.0" # Sustituir por la versión GA >= 4.1.0 verificada en el Paso 1
$uri = "https://start.spring.io/starter.zip?type=maven-project&language=java&bootVersion=$bootVersion&javaVersion=25&packaging=jar&groupId=com.codistack.ollama.sb&artifactId=Ollama-web-v2&name=Ollama-web-v2&packageName=com.codistack.ollama.sb.ollama_web_v2.app&dependencies=web,validation,data-jpa,h2,devtools,actuator"

Invoke-WebRequest -Uri $uri -OutFile starter.zip
Expand-Archive -Path starter.zip -DestinationPath . -Force
Remove-Item starter.zip
```

### macOS / Linux (bash)

```bash
BOOT_VERSION="4.1.0" # Sustituir por la versión GA >= 4.1.0 verificada en el Paso 1

curl -G https://start.spring.io/starter.zip \
  -d type=maven-project \
  -d language=java \
  -d bootVersion="$BOOT_VERSION" \
  -d javaVersion=25 \
  -d packaging=jar \
  -d groupId=com.codistack.ollama.sb \
  -d artifactId=Ollama-web-v2 \
  -d name=Ollama-web-v2 \
  -d packageName=com.codistack.ollama.sb.ollama_web_v2.app \
  -d dependencies=web,validation,data-jpa,h2,devtools,actuator \
  -o starter.zip

unzip -o starter.zip -d .
rm starter.zip
chmod +x mvnw
```

---

## Paso 3: Verificar Maven Wrapper en la raíz del proyecto

Comprueba que existan en la raíz del proyecto:

- `.mvn/wrapper/maven-wrapper.properties`
- `mvnw`
- `mvnw.cmd`

### Windows PowerShell 5.1

```powershell
Test-Path .mvn/wrapper/maven-wrapper.properties
Test-Path mvnw
Test-Path mvnw.cmd
```

Si alguno falta (por ejemplo, si el extractor omitió carpetas ocultas), regénéralo con:

```powershell
mvn wrapper:wrapper
```

### macOS / Linux (bash)

```bash
ls -la .mvn/wrapper/maven-wrapper.properties mvnw mvnw.cmd
# Si falta alguno:
# mvn wrapper:wrapper && chmod +x mvnw
```

---

## Paso 4: Configuración y ejecución local con Maven Wrapper

1. Copia `src/main/resources/application.properties` (asegúrate de que **no** exista ningún `application.yml` ni `application.yaml`) y los paquetes Java (`models`, `repositories`, `dto`, `mappers`, `services`, `controllers`) bajo `src/main/java/com/codistack/ollama/sb/ollama_web_v2/app/`.
2. Compila y ejecuta las pruebas con Maven Wrapper:

```powershell
# Windows PowerShell / CMD
.\mvnw.cmd test
```

```bash
# macOS / Linux
./mvnw test
```

3. Arranca la aplicación en local sin correr tests:

```powershell
# Windows PowerShell / CMD
.\mvnw.cmd -DskipTests spring-boot:run
```

```bash
# macOS / Linux
./mvnw -DskipTests spring-boot:run
```

### Endpoints disponibles

- **API REST Usuarios:** `http://localhost:8080/api/v1/users` (`GET`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}`)
- **Consola H2:** `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:testdb`, usuario: `sa`, contraseña vacía)
- **Actuator Health:** `http://localhost:8080/actuator/health`
