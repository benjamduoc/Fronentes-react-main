package cl.duoc.fronentes.controller;

import cl.duoc.fronentes.dto.Dtos.ContactoDto;
import cl.duoc.fronentes.dto.Dtos.ContactoRequest;
import cl.duoc.fronentes.service.ContactoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contactos")
@Tag(name = "Contacto", description = "Envío público; lectura sólo ADMIN")
public class ContactoController {
    private final ContactoService servicio;

    public ContactoController(ContactoService servicio) {
        this.servicio = servicio;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Enviar mensaje de contacto")
    public ContactoDto crear(@Valid @RequestBody ContactoRequest r) {
        return servicio.crear(r);
    }

    @GetMapping
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Listar mensajes (ADMIN)")
    public List<ContactoDto> listar() {
        return servicio.listar();
    }
}
