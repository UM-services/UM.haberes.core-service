package um.haberes.core.hexagonal.liquidaciones.actividad.infrastructure.web.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import um.haberes.core.hexagonal.liquidaciones.actividad.application.exception.ActividadException;
import um.haberes.core.hexagonal.liquidaciones.actividad.application.service.ActividadService;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.Actividad;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.ActividadPeriodo;

@RestController
@RequestMapping("/api/haberes/core/actividad")
@RequiredArgsConstructor
public class ActividadController {
    private final ActividadService service;

    @GetMapping("/legajo/{legajoId}")
    public ResponseEntity<List<Actividad>> findAllByLegajoId(@PathVariable Long legajoId) {
        return new ResponseEntity<>(service.findAllByLegajoId(legajoId), HttpStatus.OK);
    }
    @GetMapping("/unique/{legajoId}/{anho}/{mes}")
    public ResponseEntity<Actividad> findByUnique(@PathVariable Long legajoId, @PathVariable Integer anho, @PathVariable Integer mes) {
        try { return new ResponseEntity<>(service.findByUnique(legajoId, anho, mes), HttpStatus.OK); }
        catch (ActividadException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage()); }
    }
    @GetMapping("/periodo/{legajoId}/{anho}/{mes}")
    public ResponseEntity<List<ActividadPeriodo>> findAllByPeriodo(@PathVariable Long legajoId, @PathVariable Integer anho, @PathVariable Integer mes) {
        return new ResponseEntity<>(service.findAllByPeriodo(legajoId, anho, mes), HttpStatus.OK);
    }
    @PostMapping("/")
    public ResponseEntity<Actividad> add(@RequestBody Actividad actividad) {
        return new ResponseEntity<>(service.add(actividad), HttpStatus.OK);
    }
    @PutMapping("/{actividadId}")
    public ResponseEntity<Actividad> update(@RequestBody Actividad actividad, @PathVariable Long actividadId) {
        return new ResponseEntity<>(service.update(actividad, actividadId), HttpStatus.OK);
    }
}
