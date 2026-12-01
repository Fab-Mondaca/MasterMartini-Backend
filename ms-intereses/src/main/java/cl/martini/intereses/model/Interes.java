package cl.martini.intereses.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

/** Encuesta de intereses de un usuario: base para segmentar y enviar invitaciones. */
@Entity
@Table(name = "intereses")
@Getter @Setter @NoArgsConstructor
public class Interes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false, unique = true)
    private Long usuarioId;

    /** Se copia del token JWT (claim tipoNegocio). */
    @Column(name = "tipo_negocio", length = 50)
    private String tipoNegocio;

    @Enumerated(EnumType.STRING)
    @Column(name = "tamano_negocio", nullable = false, length = 20)
    private TamanoNegocio tamanoNegocio;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "interes_categorias", joinColumns = @JoinColumn(name = "interes_id"))
    @Column(name = "categoria", length = 50)
    private Set<String> categorias = new LinkedHashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "interes_tipos", joinColumns = @JoinColumn(name = "interes_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", length = 20)
    private Set<TipoContenido> tiposPreferidos = new LinkedHashSet<>();

    @Column(name = "acepta_invitaciones", nullable = false)
    private boolean aceptaInvitaciones;

    @Column(name = "actualizado_en", nullable = false)
    private LocalDateTime actualizadoEn = LocalDateTime.now();
}
