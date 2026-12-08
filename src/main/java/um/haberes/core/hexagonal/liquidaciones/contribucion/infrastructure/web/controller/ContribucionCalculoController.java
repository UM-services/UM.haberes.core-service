package um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.controller;

import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.contribucion.application.exception.ContribucionCalculoException;
import um.haberes.core.hexagonal.liquidaciones.contribucion.application.service.ContribucionCalculoService;
import um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.dto.CalculoContribucionRequest;
import um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.dto.ConciliacionResponse;
import um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.dto.ContribucionLegajoResponse;
import um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.mapper.ContribucionCalculoDtoMapper;

@RestController
@RequestMapping("/api/haberes/core/contribucion")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.recibo.enabled", havingValue = "true", matchIfMissing = true)
public class ContribucionCalculoController {

    private final ContribucionCalculoService service;
    private final ContribucionCalculoDtoMapper mapper;

    @PostMapping("/{anho}/{mes}/calcular")
    public ResponseEntity<List<ContribucionLegajoResponse>> calcular(@PathVariable Integer anho,
            @PathVariable Integer mes,
            @RequestBody(required = false) CalculoContribucionRequest request) {
        return ResponseEntity.ok(mapper.toLegajoResponse(service.calcular(anho, mes, legajos(request))));
    }

    @PostMapping("/{anho}/{mes}/conciliar")
    public ResponseEntity<ConciliacionResponse> conciliar(@PathVariable Integer anho,
            @PathVariable Integer mes,
            @RequestBody(required = false) CalculoContribucionRequest request) {
        return ResponseEntity.ok(mapper.toResponse(service.conciliar(anho, mes, legajos(request))));
    }

    private List<Long> legajos(CalculoContribucionRequest request) {
        return request == null || request.getLegajoIds() == null ? List.of() : request.getLegajoIds();
    }

    @ExceptionHandler(ContribucionCalculoException.class)
    public ResponseEntity<ProblemDetail> handleException(ContribucionCalculoException e) {
        return new ResponseEntity<>(
                ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage()),
                HttpStatus.BAD_REQUEST);
    }
}
