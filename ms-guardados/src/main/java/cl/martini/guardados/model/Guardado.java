package cl.martini.guardados.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "guardados",
        uniqueConstraints = @UniqueConstraint(name = "uk_usuario_contenido", columnNames = {"usuario_id", "contenido_id"}))
@Getter @Setter @NoArgsConstructor
public class Guardado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Siempre sale del token JWT, nunca del body. */
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "contenido_id", nullable = false)
    private Long contenidoId;

    @Column(length = 120)
    private String nota = "";

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();
}
