package um.haberes.core.hexagonal.seguridad.infrastructure.web.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.seguridad.application.exception.UsuarioException;
import um.haberes.core.hexagonal.seguridad.application.service.UsuarioService;
import um.haberes.core.hexagonal.seguridad.domain.model.CambiarClaveRequest;
import um.haberes.core.hexagonal.seguridad.domain.model.Usuario;
import um.haberes.core.hexagonal.seguridad.infrastructure.web.dto.UsuarioResumenResponse;
import um.haberes.core.hexagonal.seguridad.infrastructure.web.dto.UsuarioResponse;
import um.haberes.core.hexagonal.seguridad.infrastructure.web.mapper.UsuarioDtoMapper;

@RestController
@RequestMapping("/api/haberes/core/usuario")
@RequiredArgsConstructor
public class UsuarioController {
    private final UsuarioService service;
    private final UsuarioDtoMapper dtoMapper;

    @GetMapping("/")
    public ResponseEntity<List<UsuarioResumenResponse>> findAll() {
        List<UsuarioResumenResponse> usuarios = service.findAll().stream()
                .map(dtoMapper::toResumen).toList();
        return new ResponseEntity<>(usuarios, HttpStatus.OK);
    }

    @GetMapping("/{legajoId}")
    public ResponseEntity<UsuarioResponse> findByLegajoId(@PathVariable Long legajoId) {
        try {
            return new ResponseEntity<>(dtoMapper.toResponse(service.findByLegajoId(legajoId)), HttpStatus.OK);
        } catch (UsuarioException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @GetMapping("/lastlog/{legajoId}/{build}")
    public ResponseEntity<UsuarioResponse> updateLastLog(@PathVariable Long legajoId, @PathVariable Long build) {
        try {
            return new ResponseEntity<>(dtoMapper.toResponse(service.updateLastLog(legajoId, build)), HttpStatus.OK);
        } catch (UsuarioException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @PutMapping("/isuservalid")
    public ResponseEntity<Boolean> isUserValid(@RequestBody Usuario usuario) {
        return new ResponseEntity<>(service.isUserValid(usuario), HttpStatus.OK);
    }

    @PutMapping("/setpassword")
    public ResponseEntity<Void> setPassword(@RequestBody Usuario usuario) {
        service.setPassword(usuario);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/{legajoId}/administrador/{administrador}")
    public ResponseEntity<UsuarioResumenResponse> setAdministrador(@PathVariable Long legajoId,
            @PathVariable Integer administrador) {
        try {
            Usuario usuario = service.setAdministrador(legajoId, administrador);
            return new ResponseEntity<>(dtoMapper.toResumen(usuario), HttpStatus.OK);
        } catch (UsuarioException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @PutMapping("/cambiarclave")
    public ResponseEntity<Void> cambiarClave(@RequestBody CambiarClaveRequest request) {
        try {
            service.cambiarClave(request);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
