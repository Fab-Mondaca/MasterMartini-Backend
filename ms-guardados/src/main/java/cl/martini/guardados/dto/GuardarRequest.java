package cl.martini.guardados.dto;

import jakarta.validation.constraints.NotNull;

public record GuardarRequest(@NotNull(message = "contenidoId es obligatorio") Long contenidoId) {}
