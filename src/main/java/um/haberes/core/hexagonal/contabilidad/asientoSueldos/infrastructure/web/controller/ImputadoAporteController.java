package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service.ImputadoAporteService;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ImputadoAporte;

@RestController
@RequestMapping("/api/haberes/core/imputadoaporte")
@RequiredArgsConstructor
public class ImputadoAporteController {
    private final ImputadoAporteService service;
    @GetMapping("/periodo/{anho}/{mes}")
    public ResponseEntity<List<ImputadoAporte>> findAllByPeriodo(@PathVariable Integer anho, @PathVariable Integer mes) {
        return new ResponseEntity<>(service.findAllByPeriodo(anho, mes), HttpStatus.OK);
    }
}
