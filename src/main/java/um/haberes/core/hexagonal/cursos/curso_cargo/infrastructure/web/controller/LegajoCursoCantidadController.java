package um.haberes.core.hexagonal.cursos.curso_cargo.infrastructure.web.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.LegajoCursoCantidad;
import um.haberes.core.hexagonal.cursos.curso_cargo.application.service.LegajoCursoCantidadService;

@RestController
@RequestMapping("/api/haberes/core/legajocursoCantidad")
@RequiredArgsConstructor
public class LegajoCursoCantidadController {
    private final LegajoCursoCantidadService service;

    @GetMapping("/periodo/{anho}/{mes}")
    public ResponseEntity<List<LegajoCursoCantidad>> findAllByPeriodo(@PathVariable Integer anho, @PathVariable Integer mes) {
        return ResponseEntity.ok(service.findAllByPeriodo(anho, mes));
    }
}
