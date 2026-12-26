package um.haberes.core.hexagonal.liquidaciones.formulario.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.haberes.core.hexagonal.liquidaciones.formulario.infrastructure.service.FormularioImprimirService;
import um.haberes.core.hexagonal.liquidaciones.formulario.infrastructure.web.dto.FormularioImprimir;

@RestController
@RequestMapping("/api/haberes/core/formularioImprimir")
@RequiredArgsConstructor
public class FormularioImprimirController {
    private final FormularioImprimirService service;

    @GetMapping("/{anho}/{mes}/{dependenciaId}/{filtro}")
    public ResponseEntity<FormularioImprimir> findData(@PathVariable Integer anho, @PathVariable Integer mes,
            @PathVariable Integer dependenciaId, @PathVariable String filtro) {
        return new ResponseEntity<>(service.findData(anho, mes, dependenciaId, filtro), HttpStatus.OK);
    }
}
