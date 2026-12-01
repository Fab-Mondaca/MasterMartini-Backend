package cl.martini.contenidos.dto;

import jakarta.validation.constraints.NotNull;

public record DestacadoRequest(@NotNull(message = "Indica true o false") Boolean destacado) {}
