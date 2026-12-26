package um.haberes.core.hexagonal.liquidaciones.item.infrastructure.web.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.TotalItem;
import um.haberes.core.hexagonal.liquidaciones.item.application.service.TotalItemService;

@RestController
@RequestMapping("/api/haberes/core/totalitem")
@RequiredArgsConstructor
public class TotalItemController {
    private final TotalItemService service;

    @GetMapping("/periodo/{anho}/{mes}")
    public ResponseEntity<List<TotalItem>> findAllByPeriodo(@PathVariable Integer anho, @PathVariable Integer mes) {
        return ResponseEntity.ok(service.findAllByPeriodo(anho, mes));
    }

    @GetMapping("/unique/{anho}/{mes}/{codigoId}")
    public ResponseEntity<TotalItem> findByUnique(@PathVariable Integer anho, @PathVariable Integer mes,
            @PathVariable Integer codigoId) {
        return ResponseEntity.ok(service.findByUnique(anho, mes, codigoId));
    }
}
