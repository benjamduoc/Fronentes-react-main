package cl.duoc.fronentes.repository;

import cl.duoc.fronentes.model.Producto;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductoRepository extends JpaRepository<Producto, String> {
    @Query("select p.id from Producto p")
    List<String> todosLosIds();

    boolean existsByCategoriaId(String categoriaId);

    /** Bloqueo pesimista para que dos compras simultáneas no vendan el mismo stock. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.id in :ids")
    List<Producto> buscarYBloquear(@Param("ids") Collection<String> ids);
}
