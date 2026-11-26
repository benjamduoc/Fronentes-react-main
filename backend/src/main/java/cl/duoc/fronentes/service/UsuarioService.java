package cl.duoc.fronentes.service;

import cl.duoc.fronentes.dto.Dtos.PerfilRequest;
import cl.duoc.fronentes.dto.Dtos.RegistroRequest;
import cl.duoc.fronentes.dto.Dtos.UsuarioDto;
import cl.duoc.fronentes.dto.Dtos.UsuarioRequest;
import cl.duoc.fronentes.exception.ConflictoException;
import cl.duoc.fronentes.exception.RecursoNoEncontradoException;
import cl.duoc.fronentes.exception.SolicitudInvalidaException;
import cl.duoc.fronentes.model.Rol;
import cl.duoc.fronentes.model.Usuario;
import cl.duoc.fronentes.repository.OrdenRepository;
import cl.duoc.fronentes.repository.UsuarioRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {
    private final UsuarioRepository repo;
    private final OrdenRepository ordenes;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository repo, OrdenRepository ordenes, PasswordEncoder encoder) {
        this.repo = repo;
        this.ordenes = ordenes;
        this.encoder = encoder;
    }

    public static UsuarioDto aDto(Usuario u) {
        return new UsuarioDto(u.getId(), u.getNombreCompleto(), u.getRut(), u.getCorreo(), u.getTelefono(),
                u.getRegion(), u.getComuna(), u.getRol().valor());
    }

    @Transactional(readOnly = true)
    public List<UsuarioDto> listar() {
        return repo.findAll(Sort.by("id")).stream().map(UsuarioService::aDto).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioDto obtener(String id) {
        return aDto(buscar(id));
    }

    /** Registro público: siempre crea un usuario con rol CLIENTE. */
    @Transactional
    public synchronized UsuarioDto registrar(RegistroRequest r) {
        validarCorreoLibre(r.correo(), null);
        Usuario u = new Usuario();
        u.setId(IdGenerador.siguiente("US", 3, repo.todosLosIds()));
        u.setNombreCompleto(r.nombreCompleto().trim());
        u.setRut(r.rut());
        u.setCorreo(r.correo().trim());
        u.setContrasena(encoder.encode(r.contrasena()));
        u.setTelefono(r.telefono());
        u.setRegion(r.region());
        u.setComuna(r.comuna());
        u.setRol(Rol.CLIENTE);
        return aDto(repo.save(u));
    }

    /** Alta hecha por un administrador (puede asignar rol). */
    @Transactional
    public synchronized UsuarioDto crear(UsuarioRequest r) {
        if (r.contrasena() == null || r.contrasena().isBlank()) {
            throw new SolicitudInvalidaException("La contraseña es obligatoria");
        }
        validarCorreoLibre(r.correo(), null);
        Usuario u = new Usuario();
        u.setId(IdGenerador.siguiente("US", 3, repo.todosLosIds()));
        u.setContrasena(encoder.encode(r.contrasena()));
        copiar(u, r);
        return aDto(repo.save(u));
    }

    @Transactional
    public UsuarioDto actualizar(String id, UsuarioRequest r) {
        Usuario u = buscar(id);
        validarCorreoLibre(r.correo(), u.getId());
        Rol nuevoRol = Rol.desde(r.rol());
        if (u.getRol() == Rol.ADMIN && nuevoRol != Rol.ADMIN && repo.countByRol(Rol.ADMIN) <= 1) {
            throw new ConflictoException("Debe existir al menos un administrador");
        }
        if (r.contrasena() != null && !r.contrasena().isBlank()) {
            u.setContrasena(encoder.encode(r.contrasena()));
        }
        copiar(u, r);
        return aDto(repo.save(u));
    }

    @Transactional
    public UsuarioDto actualizarPerfil(Usuario actual, PerfilRequest r) {
        Usuario u = buscar(actual.getId());
        validarCorreoLibre(r.correo(), u.getId());
        u.setNombreCompleto(r.nombre().trim());
        u.setCorreo(r.correo().trim());
        u.setTelefono(r.telefono());
        return aDto(repo.save(u));
    }

    @Transactional
    public void eliminar(String id, Usuario solicitante) {
        Usuario u = buscar(id);
        if (u.getId().equals(solicitante.getId())) {
            throw new ConflictoException("No puedes eliminar tu propia cuenta");
        }
        if (u.getRol() == Rol.ADMIN && repo.countByRol(Rol.ADMIN) <= 1) {
            throw new ConflictoException("Debe existir al menos un administrador");
        }
        if (ordenes.existsByUsuarioId(id)) {
            throw new ConflictoException("No se puede eliminar: el usuario tiene compras asociadas");
        }
        repo.delete(u);
    }

    private void copiar(Usuario u, UsuarioRequest r) {
        u.setNombreCompleto(r.nombreCompleto().trim());
        u.setCorreo(r.correo().trim());
        u.setTelefono(r.telefono());
        u.setRegion(r.region());
        u.setComuna(r.comuna());
        u.setRol(Rol.desde(r.rol()));
    }

    private void validarCorreoLibre(String correo, String idPropio) {
        repo.findByCorreoIgnoreCase(correo.trim()).ifPresent(otro -> {
            if (!otro.getId().equals(idPropio)) throw new ConflictoException("Ese correo ya está registrado");
        });
    }

    private Usuario buscar(String id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Usuario " + id + " no encontrado"));
    }
}
