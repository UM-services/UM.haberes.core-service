package um.haberes.core.hexagonal.liquidaciones.afip.infrastructure.web.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.afip.application.exception.AfipSituacionException;
import um.haberes.core.hexagonal.liquidaciones.afip.application.service.AfipSituacionService;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.AfipSituacion;

@RestController
@RequestMapping("/api/haberes/core/afipSituacion")
@RequiredArgsConstructor
public class AfipSituacionController {
    private final AfipSituacionService service;

    @GetMapping("/")
    public ResponseEntity<List<AfipSituacion>> findAll() {
        return new ResponseEntity<>(service.findAll(), HttpStatus.OK);
    }

    @GetMapping("/{afipSituacionId}")
    public ResponseEntity<AfipSituacion> findByAfipSituacionId(@PathVariable Integer afipSituacionId) {
        try { return new ResponseEntity<>(service.findByAfipSituacionId(afipSituacionId), HttpStatus.OK); }
        catch (AfipSituacionException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage()); }
    }
}
