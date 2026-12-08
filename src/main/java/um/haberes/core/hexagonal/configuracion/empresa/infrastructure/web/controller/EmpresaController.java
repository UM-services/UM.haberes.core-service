package um.haberes.core.hexagonal.configuracion.empresa.infrastructure.web.controller;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.configuracion.empresa.application.exception.EmpresaException;
import um.haberes.core.hexagonal.configuracion.empresa.application.service.EmpresaService;
import um.haberes.core.hexagonal.configuracion.empresa.domain.model.Empresa;
import um.haberes.core.hexagonal.configuracion.empresa.infrastructure.web.dto.EmpresaRequest;
import um.haberes.core.hexagonal.configuracion.empresa.infrastructure.web.dto.EmpresaResponse;
import um.haberes.core.hexagonal.configuracion.empresa.infrastructure.web.mapper.EmpresaDtoMapper;

@RestController
@RequestMapping("/api/haberes/core/empresa")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.recibo.enabled", havingValue = "true", matchIfMissing = true)
public class EmpresaController {

    private final EmpresaService service;
    private final EmpresaDtoMapper mapper;

    @GetMapping("/actual")
    public ResponseEntity<EmpresaResponse> findActual() {
        return ResponseEntity.ok(service.findActual().map(mapper::toResponse).orElse(null));
    }

    @GetMapping("/{empresaId}")
    public ResponseEntity<EmpresaResponse> findById(@PathVariable Long empresaId) {
        return ResponseEntity.ok(mapper.toResponse(service.findById(empresaId)));
    }

    @PostMapping
    public ResponseEntity<EmpresaResponse> add(@Valid @RequestBody EmpresaRequest request) {
        Empresa created = service.add(mapper.toDomain(request));
        return new ResponseEntity<>(mapper.toResponse(created), HttpStatus.CREATED);
    }

    @PutMapping("/{empresaId}")
    public ResponseEntity<EmpresaResponse> update(@PathVariable Long empresaId,
            @Valid @RequestBody EmpresaRequest request) {
        Empresa updated = service.update(empresaId, mapper.toDomain(request));
        return ResponseEntity.ok(mapper.toResponse(updated));
    }

    @ExceptionHandler(EmpresaException.class)
    public ResponseEntity<ProblemDetail> handleEmpresaException(EmpresaException e) {
        return new ResponseEntity<>(
                ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage()),
                HttpStatus.BAD_REQUEST);
    }
}
