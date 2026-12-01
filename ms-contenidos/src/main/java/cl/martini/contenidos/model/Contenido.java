package cl.martini.contenidos.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "contenidos")
@Getter @Setter @NoArgsConstructor
public class Contenido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoContenido tipo;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 50)
    private String categoria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Nivel nivel;

    @Column(name = "duracion_min", nullable = false)
    private Integer duracionMin;

    @Column(nullable = false, length = 2000)
    private String descripcion;

    @Column(name = "video_url", length = 300)
    private String videoUrl;

    private boolean destacado;
    private boolean nuevo;
    private long visitas;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "contenido_ingredientes", joinColumns = @JoinColumn(name = "contenido_id"))
    @OrderColumn(name = "orden")
    @Column(name = "texto", length = 300)
    @Fetch(FetchMode.SUBSELECT)
    private List<String> ingredientes = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "contenido_pasos", joinColumns = @JoinColumn(name = "contenido_id"))
    @OrderColumn(name = "orden")
    @Column(name = "texto", length = 500)
    @Fetch(FetchMode.SUBSELECT)
    private List<String> pasos = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "contenido_modulos", joinColumns = @JoinColumn(name = "contenido_id"))
    @OrderColumn(name = "orden")
    @Fetch(FetchMode.SUBSELECT)
    private List<Modulo> modulos = new ArrayList<>();
}
