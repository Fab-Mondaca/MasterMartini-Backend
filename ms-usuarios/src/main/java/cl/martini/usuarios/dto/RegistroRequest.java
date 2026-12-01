package cl.martini.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Las mismas reglas que Validadores.kt de la app. */
public record RegistroRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Pattern(regexp = "^[\\p{L}][\\p{L} .'-]{2,}$", message = "Mínimo 3 letras y sin números")
        String nombre,

        @NotBlank(message = "El correo es obligatorio")
        @Pattern(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$", message = "Correo inválido")
        String correo,

        @NotBlank(message = "El teléfono es obligatorio")
        @Pattern(regexp = "^(\\+?56)?\\s?9(\\s?\\d){8}$", message = "Teléfono inválido (ej: +56912345678)")
        String telefono,

        @NotBlank(message = "El RUT de la empresa es obligatorio")
        String rutEmpresa,

        @NotBlank(message = "El tipo de negocio es obligatorio")
        String tipoNegocio,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, message = "Mínimo 6 caracteres")
        @Pattern(regexp = ".*\\d.*", message = "Debe tener al menos un número")
        String password
) {}
