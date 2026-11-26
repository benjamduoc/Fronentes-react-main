package cl.duoc.fronentes.repository;

import cl.duoc.fronentes.model.Rol;
import cl.duoc.fronentes.model.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UsuarioRepository extends JpaRepository<Usuario, String> {
    @Query("select u.id from Usuario u")
    List<String> todosLosIds();

    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCase(String correo);

    long countByRol(Rol rol);
}
