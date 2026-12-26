package um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.web.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadAcumulado;
import um.haberes.core.hexagonal.liquidaciones.novedad.application.service.NovedadAcumuladoService;

@RestController
@RequestMapping("/api/haberes/core/novedadacumulado")
@RequiredArgsConstructor
public class NovedadAcumuladoController {
    private final NovedadAcumuladoService service;

    @GetMapping("/codigo/{codigoId}/{anho}/{mes}")
    public ResponseEntity<List<NovedadAcumulado>> findAllByCodigo(@PathVariable Integer codigoId,
            @PathVariable Integer anho, @PathVariable Integer mes) {
        return ResponseEntity.ok(service.findAllByCodigo(codigoId, anho, mes));
    }
}
