package um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.web.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.TotalNovedad;
import um.haberes.core.hexagonal.liquidaciones.novedad.application.service.TotalNovedadService;

@RestController
@RequestMapping("/api/haberes/core/totalnovedad")
@RequiredArgsConstructor
public class TotalNovedadController {
    private final TotalNovedadService service;

    @GetMapping("/periodo/{anho}/{mes}")
    public ResponseEntity<List<TotalNovedad>> findAllByPeriodo(@PathVariable Integer anho, @PathVariable Integer mes) {
        return ResponseEntity.ok(service.findAllByPeriodo(anho, mes));
    }

    @GetMapping("/unique/{anho}/{mes}/{codigoId}")
    public ResponseEntity<TotalNovedad> findByUnique(@PathVariable Integer anho, @PathVariable Integer mes,
            @PathVariable Integer codigoId) {
        return ResponseEntity.ok(service.findByUnique(anho, mes, codigoId));
    }
}
