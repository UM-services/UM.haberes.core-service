package um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.web.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.AsignadoCategoria;
import um.haberes.core.hexagonal.liquidaciones.categoria.application.service.AsignadoCategoriaService;

@RestController
@RequestMapping("/api/haberes/core/asignadocategoria")
@RequiredArgsConstructor
public class AsignadoCategoriaController {
    private final AsignadoCategoriaService service;

    @GetMapping("/asignado/{dependenciaId}/{categoriaId}")
    public ResponseEntity<List<AsignadoCategoria>> findAllAsignados(@PathVariable Integer dependenciaId,
            @PathVariable Integer categoriaId) {
        return ResponseEntity.ok(service.findAllAsignados(dependenciaId, categoriaId));
    }
}
