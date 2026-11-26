package cl.duoc.fronentes.service;

import cl.duoc.fronentes.dto.Dtos.ContactoDto;
import cl.duoc.fronentes.dto.Dtos.ContactoRequest;
import cl.duoc.fronentes.model.Contacto;
import cl.duoc.fronentes.repository.ContactoRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContactoService {
    private final ContactoRepository repo;

    public ContactoService(ContactoRepository repo) {
        this.repo = repo;
    }

    private static ContactoDto aDto(Contacto c) {
        return new ContactoDto(c.getId(), c.getNombre(), c.getCorreo(), c.getMensaje(), c.getFecha().toString());
    }

    @Transactional
    public synchronized ContactoDto crear(ContactoRequest r) {
        Contacto c = new Contacto();
        c.setId(IdGenerador.siguiente("CO", 3, repo.todosLosIds()));
        c.setNombre(r.nombre().trim());
        c.setCorreo(r.correo().trim());
        c.setMensaje(r.mensaje().trim());
        c.setFecha(Instant.now());
        return aDto(repo.save(c));
    }

    @Transactional(readOnly = true)
    public List<ContactoDto> listar() {
        return repo.findAll(Sort.by("id")).stream().map(ContactoService::aDto).toList();
    }
}
