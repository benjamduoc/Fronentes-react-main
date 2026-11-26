package cl.duoc.fronentes.repository;

import cl.duoc.fronentes.model.Contacto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ContactoRepository extends JpaRepository<Contacto, String> {
    @Query("select c.id from Contacto c")
    List<String> todosLosIds();
}
