package cl.martini.contenidos.dto;

import cl.martini.contenidos.model.Modulo;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ModuloDto(
        @NotBlank(message = "El título del módulo es obligatorio") String titulo,
        @NotNull(message = "La duración del módulo es obligatoria")
        @Min(value = 1, message = "La duración debe ser mayor a 0") Integer duracionMin,
        @NotBlank(message = "El video del módulo es obligatorio") String videoUrl
) {
    public static ModuloDto de(Modulo m) {
        return new ModuloDto(m.getTitulo(), m.getDuracionMin(), m.getVideoUrl());
    }

    public Modulo aEntidad() {
        return new Modulo(titulo, duracionMin, videoUrl);
    }
}
