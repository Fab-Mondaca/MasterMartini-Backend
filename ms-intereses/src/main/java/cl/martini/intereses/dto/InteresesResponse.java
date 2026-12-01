package cl.martini.intereses.dto;

import cl.martini.intereses.model.Interes;
import cl.martini.intereses.model.TamanoNegocio;
import cl.martini.intereses.model.TipoContenido;

import java.time.LocalDateTime;
import java.util.List;

public record InteresesResponse(Long usuarioId, String tipoNegocio, TamanoNegocio tamanoNegocio,
                                List<String> categorias, List<TipoContenido> tiposPreferidos,
                                boolean aceptaInvitaciones, LocalDateTime actualizadoEn) {
    public static InteresesResponse de(Interes i) {
        return new InteresesResponse(i.getUsuarioId(), i.getTipoNegocio(), i.getTamanoNegocio(),
                List.copyOf(i.getCategorias()), List.copyOf(i.getTiposPreferidos()),
                i.isAceptaInvitaciones(), i.getActualizadoEn());
    }
}
