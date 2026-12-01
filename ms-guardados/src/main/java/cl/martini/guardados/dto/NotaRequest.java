package cl.martini.guardados.dto;

import jakarta.validation.constraints.Size;

public record NotaRequest(@Size(max = 120, message = "La nota admite máximo 120 caracteres") String nota) {}
