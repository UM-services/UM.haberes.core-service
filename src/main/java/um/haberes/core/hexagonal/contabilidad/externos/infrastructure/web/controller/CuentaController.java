package um.haberes.core.hexagonal.contabilidad.externos.infrastructure.web.controller;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.externos.application.exception.CuentaException;
import um.haberes.core.hexagonal.contabilidad.externos.application.service.CuentaService;
import um.haberes.core.hexagonal.contabilidad.externos.infrastructure.web.dto.CuentaResponse;
import um.haberes.core.hexagonal.contabilidad.externos.infrastructure.web.mapper.ExternoDtoMapper;

@RestController
@RequestMapping("/api/haberes/core/cuenta")
@RequiredArgsConstructor
public class CuentaController {
    private final CuentaService service;
    private final ExternoDtoMapper mapper;

    @GetMapping("/")
    public ResponseEntity<List<CuentaResponse>> findAll() {
        return new ResponseEntity<>(service.findAll().stream().map(mapper::toResponse).toList(), HttpStatus.OK);
    }

    @PostMapping("/search/{visible}")
    public ResponseEntity<List<CuentaResponse>> findByStrings(@RequestBody List<String> conditions, @PathVariable Boolean visible) {
        return new ResponseEntity<>(service.findByStrings(conditions, visible).stream().map(mapper::toResponse).toList(), HttpStatus.OK);
    }

    @GetMapping("/{numeroCuenta}")
    public ResponseEntity<CuentaResponse> findByNumeroCuenta(@PathVariable BigDecimal numeroCuenta) {
        try {
            return new ResponseEntity<>(mapper.toResponse(service.findByNumeroCuenta(numeroCuenta)), HttpStatus.OK);
        } catch (CuentaException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @GetMapping("/id/{cuentaContableId}")
    public ResponseEntity<CuentaResponse> findByCuentaContableId(@PathVariable Long cuentaContableId) {
        try {
            return new ResponseEntity<>(mapper.toResponse(service.findByCuentaContableId(cuentaContableId)), HttpStatus.OK);
        } catch (CuentaException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
