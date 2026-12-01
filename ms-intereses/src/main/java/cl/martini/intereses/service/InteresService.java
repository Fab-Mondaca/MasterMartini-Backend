package cl.martini.intereses.service;

import cl.martini.intereses.dto.InteresesRequest;
import cl.martini.intereses.dto.InteresesResponse;
import cl.martini.intereses.dto.SegmentosResponse;
import cl.martini.intereses.exception.ApiException;
import cl.martini.intereses.model.Categorias;
import cl.martini.intereses.model.Interes;
import cl.martini.intereses.repository.InteresRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Service
public class InteresService {

    private final InteresRepository repo;

    public InteresService(InteresRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public InteresesResponse obtener(Long usuarioId) {
        return repo.findByUsuarioId(usuarioId).map(InteresesResponse::de).orElseThrow(() ->
                new ApiException(HttpStatus.NOT_FOUND, "Aún no respondes la encuesta"));
    }

    /** Crea o actualiza (un registro por usuario). */
    @Transactional
    public InteresesResponse guardar(Long usuarioId, String tipoNegocio, InteresesRequest req) {
        for (String c : req.categorias()) {
            if (!Categorias.LISTA.contains(c)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Revisa los datos ingresados",
                        Map.of("categorias", "Categoría inválida: " + c));
            }
        }
        Interes i = repo.findByUsuarioId(usuarioId).orElseGet(() -> {
            Interes nuevo = new Interes();
            nuevo.setUsuarioId(usuarioId);
            return nuevo;
        });
        i.setTipoNegocio(tipoNegocio);
        i.setTamanoNegocio(req.tamanoNegocio());
        i.getCategorias().clear();
        i.getCategorias().addAll(new LinkedHashSet<>(req.categorias()));
        i.getTiposPreferidos().clear();
        if (req.tiposPreferidos() != null) i.getTiposPreferidos().addAll(req.tiposPreferidos());
        i.setAceptaInvitaciones(Boolean.TRUE.equals(req.aceptaInvitaciones()));
        i.setActualizadoEn(LocalDateTime.now());
        return InteresesResponse.de(repo.save(i));
    }

    @Transactional(readOnly = true)
    public SegmentosResponse segmentos() {
        List<Interes> todos = repo.findAll();
        Map<String, Long> porCategoria = new LinkedHashMap<>();
        todos.forEach(i -> i.getCategorias().forEach(c -> porCategoria.merge(c, 1L, Long::sum)));
        return new SegmentosResponse(
                todos.size(),
                porCategoria,
                contar(todos, i -> i.getTipoNegocio() == null ? "Sin dato" : i.getTipoNegocio()),
                contar(todos, i -> i.getTamanoNegocio().name()),
                todos.stream().filter(Interes::isAceptaInvitaciones).count());
    }

    private Map<String, Long> contar(List<Interes> lista, Function<Interes, String> clave) {
        Map<String, Long> m = new LinkedHashMap<>();
        lista.forEach(i -> m.merge(clave.apply(i), 1L, Long::sum));
        return m;
    }
}
