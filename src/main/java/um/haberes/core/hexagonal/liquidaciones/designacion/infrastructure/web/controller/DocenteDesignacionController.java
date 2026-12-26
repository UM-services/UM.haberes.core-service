package um.haberes.core.hexagonal.liquidaciones.designacion.infrastructure.web.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.haberes.core.hexagonal.liquidaciones.designacion.domain.model.DocenteDesignacion;
import um.haberes.core.hexagonal.liquidaciones.designacion.application.service.DocenteDesignacionService;

@RestController
@RequestMapping("/api/haberes/core/docenteDesignacion")
@RequiredArgsConstructor
public class DocenteDesignacionController {
    private final DocenteDesignacionService service;

    @GetMapping("/periodo/{anho}/{mes}")
    public ResponseEntity<List<DocenteDesignacion>> findAllByPeriodo(@PathVariable Integer anho, @PathVariable Integer mes) {
        return ResponseEntity.ok(service.findAllByPeriodo(anho, mes));
    }

    @GetMapping("/legajo/{legajoId}/{anho}/{mes}")
    public ResponseEntity<List<DocenteDesignacion>> findAllByLegajo(@PathVariable Long legajoId,
            @PathVariable Integer anho, @PathVariable Integer mes) {
        return ResponseEntity.ok(service.findAllByLegajo(legajoId, anho, mes));
    }
}
