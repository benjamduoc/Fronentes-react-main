package cl.duoc.fronentes.service;

import cl.duoc.fronentes.dto.Dtos.ClienteDto;
import cl.duoc.fronentes.dto.Dtos.DireccionDto;
import cl.duoc.fronentes.dto.Dtos.ItemDto;
import cl.duoc.fronentes.dto.Dtos.ItemRequest;
import cl.duoc.fronentes.dto.Dtos.OrdenDto;
import cl.duoc.fronentes.dto.Dtos.OrdenRequest;
import cl.duoc.fronentes.exception.ConflictoException;
import cl.duoc.fronentes.exception.RecursoNoEncontradoException;
import cl.duoc.fronentes.exception.SolicitudInvalidaException;
import cl.duoc.fronentes.model.Orden;
import cl.duoc.fronentes.model.OrdenItem;
import cl.duoc.fronentes.model.Producto;
import cl.duoc.fronentes.model.Usuario;
import cl.duoc.fronentes.repository.OrdenRepository;
import cl.duoc.fronentes.repository.ProductoRepository;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrdenService {
    private final OrdenRepository repo;
    private final ProductoRepository productos;

    public OrdenService(OrdenRepository repo, ProductoRepository productos) {
        this.repo = repo;
        this.productos = productos;
    }

    static OrdenDto aDto(Orden o) {
        return new OrdenDto(
                o.getId(),
                o.getUsuario() == null ? "INVITADO" : o.getUsuario().getId(),
                o.getFecha().toString(),
                o.getEstado(),
                new ClienteDto(o.getClienteNombre(), o.getClienteApellidos(), o.getClienteCorreo()),
                new DireccionDto(o.getDirCalle(), o.getDirDepartamento(), o.getDirRegion(), o.getDirComuna(), o.getDirIndicaciones()),
                o.getItems().stream().map(i -> new ItemDto(i.getProductoId(), i.getCantidad(), i.getPrecio())).toList());
    }

    /**
     * Lógica de la compra, todo en una transacción:
     * 1) junta líneas repetidas, 2) bloquea los productos, 3) valida existencia y stock,
     * 4) toma el precio vigente desde la BD (no del cliente), 5) descuenta stock y 6) guarda la orden.
     */
    @Transactional
    public synchronized OrdenDto crear(OrdenRequest r, Usuario comprador) {
        Map<String, Integer> pedido = new LinkedHashMap<>();
        for (ItemRequest i : r.items()) pedido.merge(i.id(), i.cantidad(), Integer::sum);

        Map<String, Producto> encontrados = productos.buscarYBloquear(pedido.keySet()).stream()
                .collect(Collectors.toMap(Producto::getId, Function.identity()));
        for (String id : pedido.keySet()) {
            if (!encontrados.containsKey(id)) throw new SolicitudInvalidaException("El producto " + id + " no existe");
        }

        List<String> sinStock = pedido.entrySet().stream()
                .filter(e -> e.getValue() > encontrados.get(e.getKey()).getStock())
                .map(e -> encontrados.get(e.getKey()).getTitulo())
                .toList();
        if (!sinStock.isEmpty()) {
            throw new ConflictoException("No hay stock suficiente de: " + String.join(", ", sinStock) + ".");
        }

        Orden o = new Orden();
        o.setId(IdGenerador.siguiente("OC", 4, repo.todosLosIds()));
        o.setUsuario(comprador);
        o.setFecha(LocalDate.now());
        o.setEstado("pagada");
        o.setClienteNombre(r.cliente().nombre().trim());
        o.setClienteApellidos(r.cliente().apellidos().trim());
        o.setClienteCorreo(r.cliente().correo().trim());
        o.setDirCalle(r.direccion().calle().trim());
        o.setDirDepartamento(vacioANull(r.direccion().departamento()));
        o.setDirRegion(r.direccion().region());
        o.setDirComuna(r.direccion().comuna());
        o.setDirIndicaciones(vacioANull(r.direccion().indicaciones()));

        pedido.forEach((id, cantidad) -> {
            Producto p = encontrados.get(id);
            p.setStock(p.getStock() - cantidad);
            o.agregarItem(new OrdenItem(id, cantidad, p.precioFinal()));
        });
        return aDto(repo.save(o));
    }

    @Transactional(readOnly = true)
    public List<OrdenDto> listar() {
        return repo.findAll(Sort.by("id")).stream().map(OrdenService::aDto).toList();
    }

    @Transactional(readOnly = true)
    public List<OrdenDto> delUsuario(Usuario u) {
        return repo.findByUsuarioIdOrderByIdDesc(u.getId()).stream().map(OrdenService::aDto).toList();
    }

    @Transactional(readOnly = true)
    public OrdenDto obtener(String id) {
        return repo.findById(id).map(OrdenService::aDto)
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden " + id + " no encontrada"));
    }

    private String vacioANull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
