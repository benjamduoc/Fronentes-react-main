package cl.duoc.fronentes.service;

import cl.duoc.fronentes.dto.Dtos.CategoriaDto;
import cl.duoc.fronentes.dto.Dtos.CategoriaRequest;
import cl.duoc.fronentes.exception.ConflictoException;
import cl.duoc.fronentes.exception.RecursoNoEncontradoException;
import cl.duoc.fronentes.model.Categoria;
import cl.duoc.fronentes.repository.CategoriaRepository;
import cl.duoc.fronentes.repository.ProductoRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoriaService {
    private final CategoriaRepository repo;
    private final ProductoRepository productos;

    public CategoriaService(CategoriaRepository repo, ProductoRepository productos) {
        this.repo = repo;
        this.productos = productos;
    }

    static CategoriaDto aDto(Categoria c) {
        return new CategoriaDto(c.getId(), c.getNombre());
    }

    @Transactional(readOnly = true)
    public List<CategoriaDto> listar() {
        return repo.findAll(Sort.by("id")).stream().map(CategoriaService::aDto).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaDto obtener(String id) {
        return aDto(buscar(id));
    }

    @Transactional
    public synchronized CategoriaDto crear(CategoriaRequest r) {
        Categoria c = new Categoria(IdGenerador.siguiente("CT", 2, repo.todosLosIds()), r.nombre().trim());
        return aDto(repo.save(c));
    }

    @Transactional
    public CategoriaDto actualizar(String id, CategoriaRequest r) {
        Categoria c = buscar(id);
        c.setNombre(r.nombre().trim());
        return aDto(repo.save(c));
    }

    @Transactional
    public void eliminar(String id) {
        Categoria c = buscar(id);
        if (productos.existsByCategoriaId(id)) {
            throw new ConflictoException("No se puede eliminar: la categoría tiene productos asociados");
        }
        repo.delete(c);
    }

    private Categoria buscar(String id) {
        return repo.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Categoría " + id + " no encontrada"));
    }
}
