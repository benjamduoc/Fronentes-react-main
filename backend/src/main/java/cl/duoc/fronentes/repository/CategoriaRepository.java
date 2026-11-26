package cl.duoc.fronentes.repository;

import cl.duoc.fronentes.model.Categoria;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CategoriaRepository extends JpaRepository<Categoria, String> {
    @Query("select c.id from Categoria c")
    List<String> todosLosIds();
}
