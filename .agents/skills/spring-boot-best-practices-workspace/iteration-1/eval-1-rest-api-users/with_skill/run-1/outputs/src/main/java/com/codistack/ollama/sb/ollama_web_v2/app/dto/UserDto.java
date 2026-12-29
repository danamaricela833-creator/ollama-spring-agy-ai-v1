package com.codistack.ollama.sb.ollama_web_v2.app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserDto(
        Long id,
        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(max = 120, message = "El nombre completo no puede superar 120 caracteres")
        String fullName,
        @NotBlank(message = "El correo electrónico es obligatorio")
        @Email(message = "El correo electrónico debe tener un formato válido")
        @Size(max = 180, message = "El correo electrónico no puede superar 180 caracteres")
        String email,
        @NotBlank(message = "El rol es obligatorio")
        @Size(max = 60, message = "El rol no puede superar 60 caracteres")
        String role
) {
}
