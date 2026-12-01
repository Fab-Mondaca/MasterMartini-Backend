package cl.martini.guardados.repository;

import cl.martini.guardados.model.Guardado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GuardadoRepository extends JpaRepository<Guardado, Long> {
    List<Guardado> findByUsuarioIdOrderByCreadoEnDesc(Long usuarioId);
    boolean existsByUsuarioIdAndContenidoId(Long usuarioId, Long contenidoId);
    Optional<Guardado> findByIdAndUsuarioId(Long id, Long usuarioId);
    long deleteByUsuarioId(Long usuarioId);
}
