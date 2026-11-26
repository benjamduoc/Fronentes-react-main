package cl.duoc.fronentes.config;

import cl.duoc.fronentes.dto.Dtos.ProductoDto;
import cl.duoc.fronentes.model.Categoria;
import cl.duoc.fronentes.model.Producto;
import cl.duoc.fronentes.model.Rol;
import cl.duoc.fronentes.model.Usuario;
import cl.duoc.fronentes.repository.CategoriaRepository;
import cl.duoc.fronentes.repository.ProductoRepository;
import cl.duoc.fronentes.repository.UsuarioRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Carga datos iniciales (categorías, productos y dos usuarios de prueba) sólo si las tablas están vacías. */
@Component
public class DataSeeder implements CommandLineRunner {
    private final CategoriaRepository categorias;
    private final ProductoRepository productos;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final ObjectMapper mapper;

    public DataSeeder(CategoriaRepository categorias, ProductoRepository productos, UsuarioRepository usuarios,
                      PasswordEncoder encoder, ObjectMapper mapper) {
        this.categorias = categorias;
        this.productos = productos;
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (categorias.count() == 0) {
            try (InputStream in = new ClassPathResource("seed/categorias.json").getInputStream()) {
                for (Categoria c : mapper.readValue(in, Categoria[].class)) categorias.save(c);
            }
            try (InputStream in = new ClassPathResource("seed/productos.json").getInputStream()) {
                for (ProductoDto d : mapper.readValue(in, ProductoDto[].class)) {
                    Producto p = new Producto();
                    p.setId(d.id());
                    p.setTitulo(d.titulo());
                    p.setPrecio(d.precio());
                    p.setStock(d.stock());
                    p.setOferta(d.oferta());
                    p.setImagen(d.imagen());
                    p.setCategoria(categorias.getReferenceById(d.categoria()));
                    productos.save(p);
                }
            }
        }
        if (usuarios.count() == 0) {
            usuarios.save(usuario("US001", "Administrador", "admin@gmail.com", "admin123", "santiago", Rol.ADMIN));
            usuarios.save(usuario("US002", "Benjamin", "benja@duoc.cl", "1234", "la granja", Rol.CLIENTE));
        }
    }

    private Usuario usuario(String id, String nombre, String correo, String clave, String comuna, Rol rol) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setNombreCompleto(nombre);
        u.setCorreo(correo);
        u.setContrasena(encoder.encode(clave));
        u.setTelefono("11111111");
        u.setRegion("metropolitana");
        u.setComuna(comuna);
        u.setRol(rol);
        return u;
    }
}
