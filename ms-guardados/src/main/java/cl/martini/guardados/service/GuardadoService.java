package cl.martini.guardados.service;

import cl.martini.guardados.client.ContenidosClient;
import cl.martini.guardados.dto.GuardadoResponse;
import cl.martini.guardados.exception.ApiException;
import cl.martini.guardados.model.Guardado;
import cl.martini.guardados.repository.GuardadoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class GuardadoService {

    private final GuardadoRepository repo;
    private final ContenidosClient contenidos;

    public GuardadoService(GuardadoRepository repo, ContenidosClient contenidos) {
        this.repo = repo;
        this.contenidos = contenidos;
    }

    public List<GuardadoResponse> listar(Long usuarioId) {
        return repo.findByUsuarioIdOrderByCreadoEnDesc(usuarioId).stream().map(GuardadoResponse::de).toList();
    }

    public GuardadoResponse guardar(Long usuarioId, Long contenidoId) {
        if (!contenidos.existe(contenidoId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "El contenido no existe");
        }
        if (repo.existsByUsuarioIdAndContenidoId(usuarioId, contenidoId)) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya está en tus guardados");
        }
        Guardado g = new Guardado();
        g.setUsuarioId(usuarioId);
        g.setContenidoId(contenidoId);
        return GuardadoResponse.de(repo.save(g));
    }

    public GuardadoResponse cambiarNota(Long usuarioId, Long id, String nota) {
        if (nota != null && nota.length() > 120) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Revisa los datos ingresados",
                    Map.of("nota", "La nota admite máximo 120 caracteres"));
        }
        Guardado g = propio(usuarioId, id);
        g.setNota(nota == null ? "" : nota.trim());
        return GuardadoResponse.de(repo.save(g));
    }

    public void quitar(Long usuarioId, Long id) {
        repo.delete(propio(usuarioId, id));
    }

    @Transactional
    public void quitarTodos(Long usuarioId) {
        repo.deleteByUsuarioId(usuarioId);
    }

    /** Si el guardado es de otra persona se responde 404 (no se revela que existe). */
    private Guardado propio(Long usuarioId, Long id) {
        return repo.findByIdAndUsuarioId(id, usuarioId).orElseThrow(() ->
                new ApiException(HttpStatus.NOT_FOUND, "El guardado no existe"));
    }
}
