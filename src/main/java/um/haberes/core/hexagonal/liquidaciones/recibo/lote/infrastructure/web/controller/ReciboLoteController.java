package um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.web.controller;

import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.recibo.application.exception.ReciboException;
import um.haberes.core.hexagonal.liquidaciones.recibo.application.service.ReciboService;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.web.dto.ReciboResumenResponse;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.web.mapper.ReciboDtoMapper;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.application.service.ReciboLoteService;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.persistence.entity.ReciboLoteJobEntity;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.web.dto.IniciarReciboLoteRequest;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.web.dto.ReciboLoteItemResponse;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.web.dto.ReciboLoteJobResponse;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.web.mapper.ReciboLoteDtoMapper;
import um.haberes.core.hexagonal.seguridad.infrastructure.security.RequierePermiso;

@RestController
@RequestMapping("/api/haberes/core/recibo/lote")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.recibo.enabled", havingValue = "true", matchIfMissing = true)
public class ReciboLoteController {

    private final ReciboLoteService service;
    private final ReciboService reciboService;
    private final ReciboLoteDtoMapper mapper;
    private final ReciboDtoMapper reciboMapper;

    @PostMapping("/{anho}/{mes}")
    @RequierePermiso("liquidacion.recibo.emitir")
    public ResponseEntity<ReciboLoteJobResponse> iniciar(@PathVariable Integer anho,
            @PathVariable Integer mes, @RequestBody(required = false) IniciarReciboLoteRequest request) {
        String tipo = request == null ? null : request.getTipo();
        List<Long> legajoIds = request == null ? null : request.getLegajoIds();
        ReciboLoteJobEntity job = service.iniciar(anho, mes, tipo, legajoIds);
        service.procesar(job.getJobId());
        return new ResponseEntity<>(mapper.toResponse(job), HttpStatus.ACCEPTED);
    }

    @PostMapping("/{jobId}/reintentar")
    @RequierePermiso("liquidacion.recibo.emitir")
    public ResponseEntity<ReciboLoteJobResponse> reintentar(@PathVariable String jobId) {
        ReciboLoteJobEntity job = service.reintentar(jobId);
        service.procesar(job.getJobId());
        return new ResponseEntity<>(mapper.toResponse(job), HttpStatus.ACCEPTED);
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<ReciboLoteJobResponse> find(@PathVariable String jobId) {
        return ResponseEntity.ok(mapper.toResponse(service.find(jobId)));
    }

    @GetMapping("/{jobId}/items")
    public ResponseEntity<List<ReciboLoteItemResponse>> items(@PathVariable String jobId) {
        return ResponseEntity.ok(service.items(jobId).stream().map(mapper::toResponse).toList());
    }

    @GetMapping("/{jobId}/recibos")
    public ResponseEntity<List<ReciboResumenResponse>> recibos(@PathVariable String jobId) {
        return ResponseEntity.ok(service.recibos(jobId).stream()
                .map(reciboMapper::toResumen).toList());
    }

    @ExceptionHandler(ReciboException.class)
    public ResponseEntity<ProblemDetail> handleException(ReciboException e) {
        return new ResponseEntity<>(
                ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage()),
                HttpStatus.BAD_REQUEST);
    }
}
