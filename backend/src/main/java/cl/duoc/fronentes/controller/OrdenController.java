package cl.duoc.fronentes.controller;

import cl.duoc.fronentes.dto.Dtos.OrdenDto;
import cl.duoc.fronentes.dto.Dtos.OrdenRequest;
import cl.duoc.fronentes.model.Usuario;
import cl.duoc.fronentes.service.OrdenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ordenes")
@Tag(name = "Órdenes", description = "Compra (pública), historial propio (autenticado) y listado general (ADMIN)")
public class OrdenController {
    private final OrdenService servicio;

    public OrdenController(OrdenService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Crear orden de compra",
            description = "Valida stock, toma precios de la BD y descuenta stock. 409 si no hay stock suficiente. "
                    + "Si se envía token, la orden queda asociada al usuario; sin token es compra de invitado.")
    public OrdenDto crear(@Valid @RequestBody OrdenRequest r,
                          @Parameter(hidden = true) @AuthenticationPrincipal Usuario actual) {
        return servicio.crear(r, actual);
    }

    @GetMapping("/mias")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Mis compras (usuario autenticado)")
    public List<OrdenDto> mias(@Parameter(hidden = true) @AuthenticationPrincipal Usuario actual) {
        return servicio.delUsuario(actual);
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Listar todas las órdenes (ADMIN)")
    public List<OrdenDto> listar() {
        return servicio.listar();
    }

    @GetMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Obtener una orden / boleta (ADMIN)")
    public OrdenDto obtener(@PathVariable String id) {
        return servicio.obtener(id);
    }
}
