package um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.web.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.AsignadoClase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.application.service.AsignadoClaseService;

@RestController
@RequestMapping("/api/haberes/core/asignadoclase")
@RequiredArgsConstructor
public class AsignadoClaseController {
    private final AsignadoClaseService service;

    @GetMapping("/asignado/{dependenciaId}/{cargoclaseId}")
    public ResponseEntity<List<AsignadoClase>> findAllAsignados(@PathVariable Integer dependenciaId,
            @PathVariable Long cargoclaseId) {
        return ResponseEntity.ok(service.findAllAsignados(dependenciaId, cargoclaseId));
    }
}
