package cl.martini.contenidos.dto;

import cl.martini.contenidos.model.Nivel;
import cl.martini.contenidos.model.TipoContenido;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ContenidoRequest(
        @NotNull(message = "El tipo es obligatorio") TipoContenido tipo,
        @NotBlank(message = "El título es obligatorio") @Size(max = 150, message = "Máximo 150 caracteres") String titulo,
        @NotBlank(message = "La categoría es obligatoria") String categoria,
        @NotNull(message = "El nivel es obligatorio") Nivel nivel,
        @NotNull(message = "La duración es obligatoria") @Min(value = 1, message = "La duración debe ser mayor a 0") Integer duracionMin,
        @NotBlank(message = "La descripción es obligatoria") @Size(max = 2000, message = "Máximo 2000 caracteres") String descripcion,
        List<String> ingredientes,
        List<String> pasos,
        @Valid List<ModuloDto> modulos,
        String videoUrl,
        Boolean destacado,
        Boolean nuevo
) {}
