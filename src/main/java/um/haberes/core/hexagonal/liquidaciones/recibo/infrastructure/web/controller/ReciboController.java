package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.web.controller;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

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
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.Recibo;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ReciboContenido;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.web.dto.AnularReciboRequest;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.web.dto.EmitirReciboRequest;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.web.dto.EntregaReciboRequest;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.web.dto.ReciboResumenResponse;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.web.dto.ReciboResponse;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.web.dto.ReciboVerificacionPublicaResponse;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.web.dto.ReciboVerificacionResponse;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.web.mapper.ReciboDtoMapper;
import um.haberes.core.util.ClientIpResolver;
import um.haberes.core.hexagonal.seguridad.infrastructure.security.RequierePermiso;

@RestController
@RequestMapping("/api/haberes/core/recibo")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.recibo.enabled", havingValue = "true", matchIfMissing = true)
public class ReciboController {

    private final ReciboService service;
    private final ReciboDtoMapper mapper;
    private final ClientIpResolver ipResolver;

    @PostMapping("/{anho}/{mes}/emitir/{legajoId}")
    @RequierePermiso("liquidacion.recibo.emitir")
    public ResponseEntity<ReciboResponse> emitir(@PathVariable Integer anho,
            @PathVariable Integer mes, @PathVariable Long legajoId,
            @RequestBody(required = false) EmitirReciboRequest request) {
        String tipo = request == null ? null : request.getTipo();
        Recibo recibo = service.emitir(legajoId, anho, mes, tipo);
        ReciboContenido contenido = service.contenido(recibo.getReciboId());
        return new ResponseEntity<>(mapper.toResponse(recibo, contenido), HttpStatus.CREATED);
    }

    @GetMapping("/{reciboId}")
    public ResponseEntity<ReciboResponse> find(@PathVariable Long reciboId) {
        Recibo recibo = service.find(reciboId);
        return ResponseEntity.ok(mapper.toResponse(recibo, service.contenido(reciboId)));
    }

    @GetMapping("/{reciboId}/contenido")
    public ResponseEntity<ReciboContenido> contenido(@PathVariable Long reciboId) {
        return ResponseEntity.ok(service.contenido(reciboId));
    }

    @GetMapping("/{anho}/{mes}/legajo/{legajoId}")
    public ResponseEntity<List<ReciboResumenResponse>> findByLegajo(@PathVariable Integer anho,
            @PathVariable Integer mes, @PathVariable Long legajoId) {
        return ResponseEntity.ok(service.findByLegajo(legajoId, anho, mes).stream()
                .map(mapper::toResumen).toList());
    }

    @GetMapping("/periodo/{anho}/{mes}")
    public ResponseEntity<List<ReciboResumenResponse>> findByPeriodo(@PathVariable Integer anho,
            @PathVariable Integer mes) {
        return ResponseEntity.ok(service.findByPeriodo(anho, mes).stream()
                .map(mapper::toResumen).toList());
    }

    @PostMapping("/{reciboId}/entrega")
    public ResponseEntity<ReciboResumenResponse> entrega(@PathVariable Long reciboId,
            @RequestBody(required = false) EntregaReciboRequest request, HttpServletRequest http) {
        String medio = request == null ? "PORTAL" : request.getMedio();
        return ResponseEntity.ok(mapper.toResumen(
                service.registrarEntrega(reciboId, medio, null, ipResolver.resolve(http))));
    }

    @PostMapping("/{reciboId}/anular")
    @RequierePermiso("liquidacion.recibo.anular")
    public ResponseEntity<ReciboResumenResponse> anular(@PathVariable Long reciboId,
            @RequestBody(required = false) AnularReciboRequest request, HttpServletRequest http) {
        String motivo = request == null ? null : request.getMotivo();
        return ResponseEntity.ok(mapper.toResumen(
                service.anular(reciboId, motivo, null, ipResolver.resolve(http))));
    }

    @GetMapping("/verificar/{codigo}")
    public ResponseEntity<ReciboVerificacionResponse> verificar(@PathVariable String codigo) {
        return ResponseEntity.ok(mapper.toVerificacion(service.findByCodigo(codigo)));
    }

    @GetMapping("/publico/{codigo}")
    public ResponseEntity<ReciboVerificacionPublicaResponse> publico(@PathVariable String codigo) {
        return ResponseEntity.ok(mapper.toVerificacionPublica(service.findByCodigo(codigo)));
    }

    @GetMapping("/publico/{codigo}/recibo")
    public ResponseEntity<ReciboResponse> reciboPublico(@PathVariable String codigo,
            HttpServletRequest http) {
        Recibo recibo = service.findByCodigo(codigo);
        service.registrarEvento(recibo.getReciboId(), "VISUALIZADO", "PORTAL", null,
                ipResolver.resolve(http));
        return ResponseEntity.ok(mapper.toResponse(recibo, service.contenido(recibo.getReciboId())));
    }

    @PostMapping("/publico/{codigo}/evento")
    public ResponseEntity<Void> eventoPublico(@PathVariable String codigo,
            @RequestBody(required = false) EntregaReciboRequest request, HttpServletRequest http) {
        Recibo recibo = service.findByCodigo(codigo);
        String medio = request == null ? "PORTAL" : request.getMedio();
        service.registrarEvento(recibo.getReciboId(), "DESCARGADO", medio, null,
                ipResolver.resolve(http));
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(ReciboException.class)
    public ResponseEntity<ProblemDetail> handleException(ReciboException e) {
        return new ResponseEntity<>(
                ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage()),
                HttpStatus.BAD_REQUEST);
    }
}
