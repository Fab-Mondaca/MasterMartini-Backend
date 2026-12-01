package cl.martini.contenidos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Modulo de un curso (se guarda en la tabla contenido_modulos). */
@Embeddable
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Modulo {
    @Column(length = 150)
    private String titulo;
    @Column(name = "duracion_min")
    private Integer duracionMin;
    @Column(name = "video_url", length = 300)
    private String videoUrl;
}
