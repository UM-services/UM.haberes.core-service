package um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.web.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.codigo.application.service.AfipConceptoSueldoService;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.AfipConceptoSueldo;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.AfipConceptoSueldoSearch;

@RestController
@RequestMapping("/api/haberes/core/afipConceptoSueldo")
@RequiredArgsConstructor
public class AfipConceptoSueldoController {
    private final AfipConceptoSueldoService service;

    @GetMapping("/{afipConceptoSueldoId}")
    public ResponseEntity<AfipConceptoSueldo> findByAfipConceptoSueldoId(@PathVariable Long afipConceptoSueldoId) {
        return new ResponseEntity<>(service.findByAfipConceptoSueldoId(afipConceptoSueldoId), HttpStatus.OK);
    }

    @PostMapping("/search")
    public ResponseEntity<List<AfipConceptoSueldoSearch>> findAllByAsignadoAndConditions(@RequestBody List<String> conditions) {
        return new ResponseEntity<>(service.findAllByAsignadoAndConditions(conditions), HttpStatus.OK);
    }
}
