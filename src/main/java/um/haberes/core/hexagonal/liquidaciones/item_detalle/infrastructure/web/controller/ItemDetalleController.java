package um.haberes.core.hexagonal.liquidaciones.item_detalle.infrastructure.web.controller;

import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.application.service.ItemDetalleService;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.infrastructure.web.dto.ItemDetalleLoteRequest;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.infrastructure.web.dto.ItemDetalleResponse;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.infrastructure.web.mapper.ItemDetalleDtoMapper;

@RestController
@RequestMapping("/api/haberes/core/item-detalle")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.recibo.enabled", havingValue = "true", matchIfMissing = true)
public class ItemDetalleController {

    private final ItemDetalleService service;
    private final ItemDetalleDtoMapper mapper;

    @GetMapping("/{anho}/{mes}/legajo/{legajoId}")
    public ResponseEntity<List<ItemDetalleResponse>> findAll(@PathVariable Integer anho,
            @PathVariable Integer mes, @PathVariable Long legajoId) {
        return ResponseEntity.ok(mapper.toResponse(service.findAll(legajoId, anho, mes)));
    }

    @PostMapping("/{anho}/{mes}/legajo/{legajoId}")
    public ResponseEntity<List<ItemDetalleResponse>> generar(@PathVariable Integer anho,
            @PathVariable Integer mes, @PathVariable Long legajoId) {
        return ResponseEntity.ok(mapper.toResponse(service.generar(legajoId, anho, mes)));
    }

    @PostMapping("/{anho}/{mes}")
    public ResponseEntity<List<ItemDetalleResponse>> generarLote(@PathVariable Integer anho,
            @PathVariable Integer mes, @Valid @RequestBody ItemDetalleLoteRequest request) {
        return ResponseEntity.ok(mapper.toResponse(service.generar(request.getLegajoIds(), anho, mes)));
    }
}
