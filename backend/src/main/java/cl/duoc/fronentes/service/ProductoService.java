package cl.duoc.fronentes.service;

import cl.duoc.fronentes.dto.Dtos.ProductoDto;
import cl.duoc.fronentes.dto.Dtos.ProductoRequest;
import cl.duoc.fronentes.exception.RecursoNoEncontradoException;
import cl.duoc.fronentes.exception.SolicitudInvalidaException;
import cl.duoc.fronentes.model.Producto;
import cl.duoc.fronentes.repository.CategoriaRepository;
import cl.duoc.fronentes.repository.ProductoRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductoService {
    private final ProductoRepository repo;
    private final CategoriaRepository categorias;

    public ProductoService(ProductoRepository repo, CategoriaRepository categorias) {
        this.repo = repo;
        this.categorias = categorias;
    }

    static ProductoDto aDto(Producto p) {
        return new ProductoDto(p.getId(), p.getTitulo(), p.getPrecio(), p.getImagen(),
                p.getCategoria().getId(), p.getStock(), p.getOferta());
    }

    @Transactional(readOnly = true)
    public List<ProductoDto> listar() {
        return repo.findAll(Sort.by("id")).stream().map(ProductoService::aDto).toList();
    }

    @Transactional(readOnly = true)
    public ProductoDto obtener(String id) {
        return aDto(buscar(id));
    }

    @Transactional
    public synchronized ProductoDto crear(ProductoRequest r) {
        Producto p = new Producto();
        p.setId(IdGenerador.siguiente("PR", 3, repo.todosLosIds()));
        copiar(p, r);
        return aDto(repo.save(p));
    }

    @Transactional
    public ProductoDto actualizar(String id, ProductoRequest r) {
        Producto p = buscar(id);
        copiar(p, r);
        return aDto(repo.save(p));
    }

    @Transactional
    public void eliminar(String id) {
        repo.delete(buscar(id));
    }

    /** Regla de negocio: la oferta debe ser un precio menor al normal (0 = sin oferta). */
    private void copiar(Producto p, ProductoRequest r) {
        int oferta = r.oferta() == null ? 0 : r.oferta();
        if (oferta > 0 && oferta >= r.precio()) {
            throw new SolicitudInvalidaException("El precio de oferta debe ser menor al precio normal");
        }
        p.setCategoria(categorias.findById(r.categoria())
                .orElseThrow(() -> new SolicitudInvalidaException("La categoría " + r.categoria() + " no existe")));
        p.setTitulo(r.titulo().trim());
        p.setPrecio(r.precio());
        p.setStock(r.stock());
        p.setOferta(oferta);
        p.setImagen(r.imagen().trim());
    }

    private Producto buscar(String id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Producto " + id + " no encontrado"));
    }
}
