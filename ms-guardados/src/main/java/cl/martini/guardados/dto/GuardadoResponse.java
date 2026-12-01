package cl.martini.guardados.dto;

import cl.martini.guardados.model.Guardado;

import java.time.LocalDateTime;

public record GuardadoResponse(Long id, Long contenidoId, String nota, LocalDateTime creadoEn) {
    public static GuardadoResponse de(Guardado g) {
        return new GuardadoResponse(g.getId(), g.getContenidoId(), g.getNota(), g.getCreadoEn());
    }
}
