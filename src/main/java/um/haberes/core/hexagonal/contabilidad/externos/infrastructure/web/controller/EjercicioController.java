package um.haberes.core.hexagonal.contabilidad.externos.infrastructure.web.controller;

import java.time.OffsetDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.externos.application.exception.EjercicioException;
import um.haberes.core.hexagonal.contabilidad.externos.application.service.EjercicioService;
import um.haberes.core.hexagonal.contabilidad.externos.infrastructure.web.dto.EjercicioResponse;
import um.haberes.core.hexagonal.contabilidad.externos.infrastructure.web.mapper.ExternoDtoMapper;

@RestController
@RequestMapping("/api/haberes/core/ejercicio")
@RequiredArgsConstructor
public class EjercicioController {
    private final EjercicioService service;
    private final ExternoDtoMapper mapper;

    @GetMapping("/periodo/{anho}/{mes}")
    public ResponseEntity<EjercicioResponse> findByPeriodo(@PathVariable Integer anho, @PathVariable Integer mes) {
        try {
            return new ResponseEntity<>(mapper.toResponse(service.findByPeriodo(anho, mes)), HttpStatus.OK);
        } catch (EjercicioException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @GetMapping("/fecha/{fecha}")
    public ResponseEntity<EjercicioResponse> findByFecha(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fecha) {
        try {
            return new ResponseEntity<>(mapper.toResponse(service.findByFecha(fecha)), HttpStatus.OK);
        } catch (EjercicioException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
