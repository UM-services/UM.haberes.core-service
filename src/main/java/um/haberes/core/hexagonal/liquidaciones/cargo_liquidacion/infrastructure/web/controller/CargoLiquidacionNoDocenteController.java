package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.web.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacionNoDocente;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.service.CargoLiquidacionNoDocenteService;

@RestController
@RequestMapping("/api/haberes/core/cargoLiquidacionNoDocente")
@RequiredArgsConstructor
public class CargoLiquidacionNoDocenteController {
    private final CargoLiquidacionNoDocenteService service;

    @GetMapping("/periodo/{anho}/{mes}")
    public ResponseEntity<List<CargoLiquidacionNoDocente>> findAllByPeriodo(@PathVariable Integer anho, @PathVariable Integer mes) {
        return ResponseEntity.ok(service.findAllByPeriodo(anho, mes));
    }
}
