package um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.web.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.novedad.application.service.NovedadExisteService;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadExiste;

@RestController
@RequestMapping("/api/haberes/core/novedadExiste")
@RequiredArgsConstructor
public class NovedadExisteController {
    private final NovedadExisteService service;

    @GetMapping("/periodo/{anho}/{mes}")
    public ResponseEntity<List<NovedadExiste>> findAllByPeriodo(@PathVariable Integer anho,
                                                                @PathVariable Integer mes) {
        return new ResponseEntity<>(service.findAllByPeriodo(anho, mes), HttpStatus.OK);
    }
}
