package cl.martini.contenidos.dto;

import cl.martini.contenidos.model.Contenido;
import cl.martini.contenidos.model.Nivel;
import cl.martini.contenidos.model.TipoContenido;

import java.util.List;

/** Mismos nombres de campo que la data class Contenido de la app Kotlin. */
public record ContenidoResponse(
        Long id, TipoContenido tipo, String titulo, String categoria, Nivel nivel, int duracionMin,
        String descripcion, List<String> ingredientes, List<String> pasos, List<ModuloDto> modulos,
        String videoUrl, boolean destacado, boolean nuevo, long visitas
) {
    public static ContenidoResponse de(Contenido c) {
        return new ContenidoResponse(c.getId(), c.getTipo(), c.getTitulo(), c.getCategoria(), c.getNivel(),
                c.getDuracionMin(), c.getDescripcion(), List.copyOf(c.getIngredientes()), List.copyOf(c.getPasos()),
                c.getModulos().stream().map(ModuloDto::de).toList(),
                c.getVideoUrl(), c.isDestacado(), c.isNuevo(), c.getVisitas());
    }
}
