package um.haberes.core.hexagonal.liquidaciones.bono.infrastructure.web.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.bono.application.service.BonoImpresionService;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.model.BonoImpresion;

@RestController
@RequestMapping("/api/haberes/core/bonoimpresion")
@RequiredArgsConstructor
public class BonoImpresionController {
    private final BonoImpresionService service;

    @PostMapping("/")
    public ResponseEntity<BonoImpresion> add(@RequestBody BonoImpresion bonoimpresion) {
        return new ResponseEntity<>(service.add(bonoimpresion), HttpStatus.OK);
    }
}
