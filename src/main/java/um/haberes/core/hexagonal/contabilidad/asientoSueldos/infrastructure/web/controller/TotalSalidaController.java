package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.exception.TotalSalidaException;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service.TotalSalidaService;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.TotalSalida;

@RestController
@RequestMapping("/api/haberes/core/totalsalida")
@RequiredArgsConstructor
public class TotalSalidaController {
    private final TotalSalidaService service;

    @GetMapping("/periodo/{anho}/{mes}")
    public ResponseEntity<TotalSalida> findAByPeriodo(@PathVariable Integer anho, @PathVariable Integer mes) {
        try { return new ResponseEntity<>(service.findByPeriodo(anho, mes), HttpStatus.OK); }
        catch (TotalSalidaException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage()); }
    }
}
