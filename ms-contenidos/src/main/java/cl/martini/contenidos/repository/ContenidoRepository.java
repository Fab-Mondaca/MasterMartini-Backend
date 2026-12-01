package cl.martini.contenidos.repository;

import cl.martini.contenidos.model.Contenido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ContenidoRepository extends JpaRepository<Contenido, Long> {

    @Modifying
    @Query("update Contenido c set c.visitas = c.visitas + 1 where c.id = :id")
    int sumarVisita(@Param("id") Long id);
}
