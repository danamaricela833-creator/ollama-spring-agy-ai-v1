# Inicialización del proyecto — Ollama-web-v2 (Catálogo de Productos)

Este documento incluye los comandos para inicializar el proyecto Spring Boot con Spring Initializr (`start.spring.io`) en Windows (PowerShell) o Linux/macOS (Bash), así como los pasos para ejecutarlo localmente con la base de datos H2 en memoria.

## Requisitos previos

- **Java 21** (JDK 21 o superior)
- **Maven 3.9+** (o usar el Maven Wrapper `./mvnw` generado por Spring Initializr)

## Opción 1: Inicialización en Windows (PowerShell)

```powershell
# Descargar el proyecto base desde Spring Initializr
$params = @{
    type         = "maven-project"
    language     = "java"
    bootVersion  = "3.4.3"
    baseDir      = "ollama-web-v2-catalog"
    groupId      = "com.ollamaweb"
    artifactId   = "catalog"
    name         = "Ollama Web v2 Catalog"
    description  = "Monolito Spring Web + Thymeleaf para gestión de catálogo de productos"
    packageName  = "com.ollamaweb.catalog"
    packaging    = "jar"
    javaVersion  = "21"
    dependencies = "web,thymeleaf,data-jpa,h2,validation,devtools"
}

$query = ($params.GetEnumerator() | ForEach-Object { "$($_.Key)=$([uri]::EscapeDataString($_.Value))" }) -join "&"
Invoke-WebRequest -Uri "https://start.spring.io/starter.zip?$query" -OutFile "ollama-web-v2-catalog.zip"

# Descomprimir el proyecto
Expand-Archive -Path "ollama-web-v2-catalog.zip" -DestinationPath "." -Force
Remove-Item "ollama-web-v2-catalog.zip"
```

## Opción 2: Inicialización en Linux / macOS (curl)

```bash
curl https://start.spring.io/starter.zip \
  -d type=maven-project \
  -d language=java \
  -d bootVersion=3.4.3 \
  -d baseDir=ollama-web-v2-catalog \
  -d groupId=com.ollamaweb \
  -d artifactId=catalog \
  -d name="Ollama Web v2 Catalog" \
  -d description="Monolito Spring Web + Thymeleaf para gestion de catalogo de productos" \
  -d packageName=com.ollamaweb.catalog \
  -d packaging=jar \
  -d javaVersion=21 \
  -d dependencies=web,thymeleaf,data-jpa,h2,validation,devtools \
  -o ollama-web-v2-catalog.zip

unzip ollama-web-v2-catalog.zip
rm ollama-web-v2-catalog.zip
```

## Opción 3: Con Spring Boot CLI

```bash
spring init \
  --build=maven \
  --java-version=21 \
  --group-id=com.ollamaweb \
  --artifact-id=catalog \
  --package-name=com.ollamaweb.catalog \
  --dependencies=web,thymeleaf,data-jpa,h2,validation,devtools \
  ollama-web-v2-catalog
```

## Ejecución del proyecto

Una vez copiados los archivos fuente (`pom.xml` y `src/`) en el directorio del proyecto:

```powershell
# Windows (PowerShell)
.\mvnw.cmd spring-boot:run
```

```bash
# Linux / macOS
./mvnw spring-boot:run
```

## Rutas disponibles

- **Aplicación web (Catálogo de productos):** `http://localhost:8080/products`
- **Crear nuevo producto:** `http://localhost:8080/products/new`
- **Consola web de H2:** `http://localhost:8080/h2-console`
  - **JDBC URL:** `jdbc:h2:mem:ollama_catalog_db`
  - **User Name:** `sa`
  - **Password:** *(vacío)*
