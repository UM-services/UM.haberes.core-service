package um.haberes.core.hexagonal.cursos.curso.infrastructure.web.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.cursos.curso.application.service.NivelService;
import um.haberes.core.hexagonal.cursos.curso.domain.model.Nivel;

@RestController
@RequestMapping("/api/haberes/core/nivel")
@RequiredArgsConstructor
public class NivelController {
    private final NivelService service;
    @GetMapping("/") public ResponseEntity<List<Nivel>> findAll() { return ResponseEntity.ok(service.findAll()); }
}
