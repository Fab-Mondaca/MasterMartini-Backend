package cl.martini.intereses.dto;

import cl.martini.intereses.model.TamanoNegocio;
import cl.martini.intereses.model.TipoContenido;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record InteresesRequest(
        @NotNull(message = "El tamaño del negocio es obligatorio") TamanoNegocio tamanoNegocio,
        @NotEmpty(message = "Elige al menos una categoría") List<String> categorias,
        List<TipoContenido> tiposPreferidos,
        Boolean aceptaInvitaciones
) {}
