package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import feign.FeignException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.service.OrdenPagoAcreditacionService;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.dto.OrdenPagoAcreditacionRequest;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.dto.OrdenPagoAcreditacionResponse;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.mapper.OrdenPagoAcreditacionDtoMapper;

@RestController
@RequestMapping("/api/haberes/core/acreditacion/orden-pago")
@RequiredArgsConstructor
public class OrdenPagoAcreditacionController {

    private final OrdenPagoAcreditacionService ordenPagoService;
    private final OrdenPagoAcreditacionDtoMapper dtoMapper;

    @GetMapping("/{anho}/{mes}/{fechaPago}")
    public OrdenPagoAcreditacionResponse estado(@PathVariable Integer anho, @PathVariable Integer mes,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaPago) {
        return dtoMapper.toResponse(ordenPagoService.estado(anho, mes, fechaPago));
    }

    @PostMapping({ "", "/" })
    public ResponseEntity<OrdenPagoAcreditacionResponse> generar(
            @Valid @RequestBody OrdenPagoAcreditacionRequest request) {
        try {
            return ResponseEntity.ok(dtoMapper.toResponse(ordenPagoService.generar(request.getAnho(),
                    request.getMes(), request.getFechaPago(), request.isForzarParcial())));
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo contactar a tesoreria-core para generar la orden de pago: " + e.getMessage());
        }
    }
}
