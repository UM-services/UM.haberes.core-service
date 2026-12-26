package um.haberes.core.hexagonal.personas.persona.infrastructure.web.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.personas.persona.application.exception.ContactoException;
import um.haberes.core.hexagonal.personas.persona.application.service.ContactoService;
import um.haberes.core.hexagonal.personas.persona.domain.model.Contacto;

@RestController
@RequestMapping("/api/haberes/core/contacto")
@RequiredArgsConstructor
public class ContactoController {
    private final ContactoService service;

    @GetMapping("/")
    public ResponseEntity<List<Contacto>> findAll() {
        return new ResponseEntity<>(service.findAll(), HttpStatus.OK);
    }

    @PostMapping("/legajos")
    public ResponseEntity<List<Contacto>> findAllLegajos(@RequestBody List<Long> legajos) {
        return new ResponseEntity<>(service.findAllLegajos(legajos), HttpStatus.OK);
    }

    @GetMapping("/{legajoId}")
    public ResponseEntity<Contacto> findByLegajoId(@PathVariable Long legajoId) {
        try {
            return new ResponseEntity<>(service.findByLegajoId(legajoId), HttpStatus.OK);
        } catch (ContactoException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @PostMapping("/")
    public ResponseEntity<Contacto> add(@RequestBody Contacto contacto) {
        return new ResponseEntity<>(service.add(contacto), HttpStatus.OK);
    }

    @PutMapping("/{legajoId}")
    public ResponseEntity<Contacto> update(@RequestBody Contacto contacto, @PathVariable Long legajoId) {
        return new ResponseEntity<>(service.update(contacto, legajoId), HttpStatus.OK);
    }

    @DeleteMapping("/{legajoId}")
    public ResponseEntity<Void> delete(@PathVariable Long legajoId) {
        service.delete(legajoId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
