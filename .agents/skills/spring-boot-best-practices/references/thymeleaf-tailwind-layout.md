# Thymeleaf + Tailwind CSS Layout Reference

Plantillas base reutilizables para monolitos e interfaces web con **Spring Web + Thymeleaf + Tailwind CSS**, usando HTML semántico (`<header>`, `<nav>`, `<main>`, `<footer>`) y contenido principal centrado (`max-w-* mx-auto`) sin requerir dependencias adicionales de dialectos de layout.

## Estructura recomendada en `src/main/resources/templates/`

```text
src/main/resources/templates/
├── layouts/
│   └── base.html
├── fragments/
│   ├── header.html
│   └── footer.html
└── users/
    ├── list.html
    └── form.html
```

---

## 1. Layout principal (`templates/layouts/base.html`)

Define el fragmento `layout(title, content)` que envuelve cualquier vista de dominio con el `header` (con `navbar`), el `<main>` centrado (`max-w-6xl mx-auto`) y el `footer`.

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org"
      th:fragment="layout(title, content)">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title th:replace="${title}">Aplicación Spring Boot</title>
    <script src="https://cdn.jsdelivr.net/npm/@tailwindcss/browser@4"></script>
</head>
<body class="min-h-screen flex flex-col bg-slate-50 text-slate-900 antialiased">

    <div th:replace="~{fragments/header :: siteHeader}"></div>

    <main class="flex-1 w-full max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <th:block th:replace="${content}"></th:block>
    </main>

    <div th:replace="~{fragments/footer :: siteFooter}"></div>

</body>
</html>
```

> **Nota para producción:** Para entornos de producción sin CDN externo, compila Tailwind CSS hacia `src/main/resources/static/css/app.css` y enlázalo con `<link rel="stylesheet" th:href="@{/css/app.css}">`.

---

## 2. Header y Navbar (`templates/fragments/header.html`)

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org">
<body>
<header th:fragment="siteHeader" class="bg-white border-b border-slate-200 shadow-xs">
    <nav aria-label="Navegación principal"
         class="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between">
        <a th:href="@{/}" class="text-lg font-semibold tracking-tight text-slate-900 hover:text-indigo-600">
            Mi Aplicación
        </a>

        <ul class="flex items-center gap-6 text-sm font-medium text-slate-600">
            <li>
                <a th:href="@{/}" class="hover:text-indigo-600 transition-colors">Inicio</a>
            </li>
            <li>
                <a th:href="@{/users}" class="hover:text-indigo-600 transition-colors">Usuarios</a>
            </li>
            <li>
                <a th:href="@{/users/new}"
                   class="inline-flex items-center rounded-lg bg-indigo-600 px-3.5 py-2 text-white hover:bg-indigo-700 transition-colors">
                    Nuevo registro
                </a>
            </li>
        </ul>
    </nav>
</header>
</body>
</html>
```

---

## 3. Footer (`templates/fragments/footer.html`)

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org">
<body>
<footer th:fragment="siteFooter" class="bg-white border-t border-slate-200 mt-auto">
    <div class="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-6 flex flex-col sm:flex-row items-center justify-between gap-2 text-sm text-slate-500">
        <p>&copy; <span th:text="${#temporals.year(#temporals.createNow())}">2026</span> Mi Aplicación</p>
        <p>Construido con Spring Boot, Thymeleaf y Tailwind CSS</p>
    </div>
</footer>
</body>
</html>
```

---

## 4. Vista de ejemplo por dominio (`templates/users/list.html`)

```html
<!DOCTYPE html>
<html lang="es" xmlns:th="http://www.thymeleaf.org"
      th:replace="~{layouts/base :: layout(~{::title}, ~{::section})}">
<head>
    <title>Usuarios — Mi Aplicación</title>
</head>
<body>
<section class="space-y-6">
    <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
            <h1 class="text-2xl font-bold tracking-tight text-slate-900">Usuarios</h1>
            <p class="mt-1 text-sm text-slate-600">
                Listado gestionado mediante DTOs record y arquitectura en capas.
            </p>
        </div>
        <a th:href="@{/users/new}"
           class="inline-flex items-center justify-center rounded-lg bg-indigo-600 px-4 py-2 text-sm font-medium text-white hover:bg-indigo-700 transition-colors">
            + Crear usuario
        </a>
    </div>

    <div th:if="${#lists.isEmpty(users)}"
         class="rounded-xl border border-dashed border-slate-300 bg-white p-10 text-center text-slate-500">
        Aún no existen usuarios registrados.
    </div>

    <div th:unless="${#lists.isEmpty(users)}"
         class="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-xs">
        <table class="min-w-full divide-y divide-slate-200 text-sm">
            <thead class="bg-slate-50 text-left font-semibold text-slate-700">
                <tr>
                    <th scope="col" class="px-4 py-3">ID</th>
                    <th scope="col" class="px-4 py-3">Nombre completo</th>
                    <th scope="col" class="px-4 py-3">Correo</th>
                    <th scope="col" class="px-4 py-3">Rol</th>
                </tr>
            </thead>
            <tbody class="divide-y divide-slate-100">
                <tr th:each="user : ${users}" class="hover:bg-slate-50">
                    <td class="px-4 py-3 font-mono text-slate-500" th:text="${user.id}">1</td>
                    <td class="px-4 py-3 font-medium text-slate-900" th:text="${user.fullName}">Ada Lovelace</td>
                    <td class="px-4 py-3 text-slate-600" th:text="${user.email}">ada@example.com</td>
                    <td class="px-4 py-3">
                        <span class="inline-flex rounded-full bg-indigo-50 px-2.5 py-0.5 text-xs font-medium text-indigo-700"
                              th:text="${user.role}">ADMIN</span>
                    </td>
                </tr>
            </tbody>
        </table>
    </div>
</section>
</body>
</html>
```

---

## 5. Controlador MVC de ejemplo (`controllers/UserAccountViewController.java`)

Delega en `UserAccountService`, valida con `@Valid` y pasa únicamente DTOs `record` al `Model`:

```java
package com.codistack.ollama.sb.mi_proyecto.app.controllers;

import com.codistack.ollama.sb.mi_proyecto.app.dto.UserAccountDto;
import com.codistack.ollama.sb.mi_proyecto.app.services.UserAccountService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/users")
public class UserAccountViewController {

    private final UserAccountService service;

    public UserAccountViewController(UserAccountService service) {
        this.service = service;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", service.findAll());
        return "users/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("user", new UserAccountDto(null, "", "", "USER"));
        return "users/form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("user") UserAccountDto user,
            BindingResult bindingResult
    ) {
        if (bindingResult.hasErrors()) {
            return "users/form";
        }
        service.create(user);
        return "redirect:/users";
    }
}
```
