package um.haberes.core.hexagonal.liquidaciones.situacion.infrastructure.web.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.situacion.application.service.SituacionService;
import um.haberes.core.hexagonal.liquidaciones.situacion.domain.model.Situacion;

@RestController
@RequestMapping("/api/haberes/core/situacion")
@RequiredArgsConstructor
public class SituacionController {
    private final SituacionService service;
    @GetMapping("/")
    public ResponseEntity<List<Situacion>> findAll() { return ResponseEntity.ok(service.findAll()); }
    @GetMapping("/{situacionId}")
    public ResponseEntity<Situacion> findBySituacionID(@PathVariable Integer situacionId) {
        return ResponseEntity.ok(service.findBySituacionId(situacionId));
    }
}
