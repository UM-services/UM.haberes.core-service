package um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.controller;

import java.util.List;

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
import um.haberes.core.hexagonal.liquidaciones.contribucion.application.exception.ControlContribucionException;
import um.haberes.core.hexagonal.liquidaciones.contribucion.application.service.ControlContribucionService;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ControlContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.dto.ControlContribucionLoteRequest;
import um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.dto.ControlContribucionResponse;
import um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.dto.CopiarContribucionRequest;
import um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.dto.ValidacionContribucionResponse;
import um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.mapper.ControlContribucionDtoMapper;

@RestController
@RequestMapping("/api/haberes/core/contribucion")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.recibo.enabled", havingValue = "true", matchIfMissing = true)
public class ControlContribucionController {

    private final ControlContribucionService service;
    private final ControlContribucionDtoMapper mapper;

    @GetMapping("/{anho}/{mes}")
    public ResponseEntity<List<ControlContribucionResponse>> findAll(@PathVariable Integer anho,
            @PathVariable Integer mes) {
        return ResponseEntity.ok(mapper.toResponse(service.findAll(anho, mes)));
    }

    @PutMapping("/{anho}/{mes}")
    public ResponseEntity<List<ControlContribucionResponse>> replace(@PathVariable Integer anho,
            @PathVariable Integer mes, @Valid @RequestBody ControlContribucionLoteRequest request) {
        List<ControlContribucion> filas = mapper.toDomain(request.getFilas());
        return ResponseEntity.ok(mapper.toResponse(service.replace(anho, mes, filas)));
    }

    @PostMapping("/{anho}/{mes}/seed")
    public ResponseEntity<List<ControlContribucionResponse>> seed(@PathVariable Integer anho,
            @PathVariable Integer mes,
            @RequestBody(required = false) CopiarContribucionRequest request) {
        boolean sobrescribir = request != null && request.isSobrescribir();
        return ResponseEntity.ok(mapper.toResponse(service.seed(anho, mes, sobrescribir)));
    }

    @PostMapping("/{anho}/{mes}/copiar")
    public ResponseEntity<List<ControlContribucionResponse>> copiar(@PathVariable Integer anho,
            @PathVariable Integer mes,
            @RequestBody(required = false) CopiarContribucionRequest request) {
        boolean sobrescribir = request != null && request.isSobrescribir();
        return ResponseEntity.ok(mapper.toResponse(service.copiar(anho, mes, sobrescribir)));
    }

    @PostMapping("/{anho}/{mes}/validar")
    public ResponseEntity<ValidacionContribucionResponse> validar(@PathVariable Integer anho,
            @PathVariable Integer mes, @Valid @RequestBody ControlContribucionLoteRequest request) {
        List<String> errores = service.validar(anho, mes, mapper.toDomain(request.getFilas()));
        return ResponseEntity.ok(new ValidacionContribucionResponse(errores.isEmpty(), errores));
    }

    @ExceptionHandler(ControlContribucionException.class)
    public ResponseEntity<ProblemDetail> handleException(ControlContribucionException e) {
        return new ResponseEntity<>(
                ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage()),
                HttpStatus.BAD_REQUEST);
    }
}
