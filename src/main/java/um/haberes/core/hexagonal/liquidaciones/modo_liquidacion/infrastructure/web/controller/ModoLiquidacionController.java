package um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.infrastructure.web.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.application.service.ModoLiquidacionService;
import um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.domain.model.ModoLiquidacion;

@RestController
@RequestMapping("/api/haberes/core/modoLiquidacion")
@RequiredArgsConstructor
public class ModoLiquidacionController {
    private final ModoLiquidacionService service;

    @GetMapping("/")
    public ResponseEntity<List<ModoLiquidacion>> findAll() {
        return new ResponseEntity<>(service.findAll(), HttpStatus.OK);
    }

    @GetMapping("/{modoLiquidacionId}")
    public ResponseEntity<ModoLiquidacion> findByModoLiquidacionId(@PathVariable Integer modoLiquidacionId) {
        return new ResponseEntity<>(service.findByModoLiquidacionId(modoLiquidacionId), HttpStatus.OK);
    }
}
