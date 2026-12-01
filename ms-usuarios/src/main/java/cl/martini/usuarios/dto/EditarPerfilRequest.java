package cl.martini.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record EditarPerfilRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Pattern(regexp = "^[\\p{L}][\\p{L} .'-]{2,}$", message = "Mínimo 3 letras y sin números")
        String nombre,

        @NotBlank(message = "El teléfono es obligatorio")
        @Pattern(regexp = "^(\\+?56)?\\s?9(\\s?\\d){8}$", message = "Teléfono inválido (ej: +56912345678)")
        String telefono
) {}
