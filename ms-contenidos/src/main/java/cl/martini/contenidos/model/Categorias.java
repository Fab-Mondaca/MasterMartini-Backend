package cl.martini.contenidos.model;

import java.util.List;

/** Las mismas categorias que ContenidoRepository.kt de la app. */
public final class Categorias {
    public static final List<String> LISTA = List.of(
            "Chocolatería", "Pastelería", "Heladería", "Bollería", "Masas", "Empanadas", "Galletería");

    private Categorias() {}
}
