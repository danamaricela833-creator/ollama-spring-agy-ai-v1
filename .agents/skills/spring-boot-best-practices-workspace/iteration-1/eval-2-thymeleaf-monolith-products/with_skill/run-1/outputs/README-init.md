# Inicialización del proyecto Spring Boot — `Ollama-web-v2`

Guía de inicialización del monolito web Spring Boot (Spring Web + Thymeleaf + Tailwind CSS + Spring Data JPA + H2) utilizando **Spring Initializr** (`https://start.spring.io/`), **Java 25**, **Spring Boot 4.1.0+ (GA)** y **Maven Wrapper**.

---

## 1. Verificar la última versión estable (GA) de Spring Boot >= 4.1.0

Antes de ejecutar la descarga, verifica la versión estable más reciente (GA, **sin** `-SNAPSHOT`, `-M*` ni `-RC*`) que sea `>= 4.1.0` consultando:

- `https://start.spring.io/metadata/client` (campos `bootVersion.values` / `bootVersion.default`)
- `https://spring.io/projects/spring-boot`

### Consulta rápida en Windows PowerShell 5.1

```powershell
$meta = Invoke-RestMethod -Uri "https://start.spring.io/metadata/client"
$meta.bootVersion.values | Where-Object { $_.id -notmatch "SNAPSHOT|M\d+|RC\d+" } | Select-Object id, name
```

### Consulta rápida en macOS / Linux

```bash
curl -s https://start.spring.io/metadata/client | grep -oE '"id":"[0-9]+\.[0-9]+\.[0-9]+"'
```

Usa la versión GA resultante (por ejemplo `4.1.0`) en el parámetro `bootVersion` de los comandos siguientes.

---

## 2. Parámetros obligatorios de Spring Initializr

| Parámetro | Valor |
| :--- | :--- |
| `type` | `maven-project` |
| `language` | `java` |
| `bootVersion` | `4.1.0` *(ajustar si existe una versión GA superior >= 4.1.0)* |
| `javaVersion` | `25` |
| `packaging` | `jar` |
| `groupId` | `com.codistack.ollama.sb` |
| `artifactId` | `Ollama-web-v2` |
| `name` | `Ollama-web-v2` |
| `packageName` | `com.codistack.ollama.sb.ollama_web_v2.app` |
| `dependencies` | `web,validation,data-jpa,h2,devtools,actuator,thymeleaf` |

---

## 3. Comando de descarga e inicialización

### Windows PowerShell 5.1

```powershell
$bootVersion = "4.1.0"
$uri = "https://start.spring.io/starter.zip?type=maven-project&language=java&bootVersion=$bootVersion&javaVersion=25&packaging=jar&groupId=com.codistack.ollama.sb&artifactId=Ollama-web-v2&name=Ollama-web-v2&packageName=com.codistack.ollama.sb.ollama_web_v2.app&dependencies=web,validation,data-jpa,h2,devtools,actuator,thymeleaf"

Invoke-WebRequest -Uri $uri -OutFile starter.zip
Expand-Archive -Path starter.zip -DestinationPath . -Force
Remove-Item starter.zip
```

### macOS / Linux (bash)

```bash
BOOT_VERSION="4.1.0"

curl -G https://start.spring.io/starter.zip \
  -d type=maven-project \
  -d language=java \
  -d bootVersion="${BOOT_VERSION}" \
  -d javaVersion=25 \
  -d packaging=jar \
  -d groupId=com.codistack.ollama.sb \
  -d artifactId=Ollama-web-v2 \
  -d name=Ollama-web-v2 \
  -d packageName=com.codistack.ollama.sb.ollama_web_v2.app \
  -d dependencies=web,validation,data-jpa,h2,devtools,actuator,thymeleaf \
  -o starter.zip

unzip -o starter.zip -d .
rm starter.zip
chmod +x mvnw
```

---

## 4. Verificación del Maven Wrapper en la raíz

Tras descomprimir `starter.zip`, confirma que existen en la raíz del repositorio:

- `.mvn/wrapper/maven-wrapper.properties`
- `./mvnw`
- `./mvnw.cmd`

### Comprobación en Windows PowerShell 5.1

```powershell
Test-Path .mvn/wrapper/maven-wrapper.properties
Test-Path ./mvnw
Test-Path ./mvnw.cmd
```

Si falta alguno de los archivos del wrapper, regénéralos ejecutando:

```powershell
mvn wrapper:wrapper
```

---

## 5. Ejecución local y pruebas con Maven Wrapper

### Arrancar la aplicación localmente (sin ejecutar pruebas)

- **Windows PowerShell / CMD:**
  ```powershell
  .\mvnw.cmd -DskipTests spring-boot:run
  ```
- **Linux / macOS:**
  ```bash
  ./mvnw -DskipTests spring-boot:run
  ```

### Compilar y ejecutar pruebas

- **Windows PowerShell / CMD:**
  ```powershell
  .\mvnw.cmd test
  ```
- **Linux / macOS:**
  ```bash
  ./mvnw test
  ```

### URLs locales principales

- Catálogo de productos: `http://localhost:8080/products`
- Formulario nuevo producto: `http://localhost:8080/products/new`
- Consola H2: `http://localhost:8080/h2-console` (`JDBC URL`: `jdbc:h2:mem:testdb`, `User Name`: `sa`, `Password`: vacío)
