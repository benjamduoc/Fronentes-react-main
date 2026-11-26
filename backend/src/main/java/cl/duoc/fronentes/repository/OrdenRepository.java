package cl.duoc.fronentes.repository;

import cl.duoc.fronentes.model.Orden;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrdenRepository extends JpaRepository<Orden, String> {
    @Query("select o.id from Orden o")
    List<String> todosLosIds();

    List<Orden> findByUsuarioIdOrderByIdDesc(String usuarioId);

    boolean existsByUsuarioId(String usuarioId);
}
