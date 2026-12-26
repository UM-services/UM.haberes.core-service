package um.haberes.core.hexagonal.configuracion.build.infrastructure.web.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.configuracion.build.application.service.BuildService;
import um.haberes.core.hexagonal.configuracion.build.domain.model.Build;

@RestController
@RequestMapping("/api/haberes/core/build")
@RequiredArgsConstructor
public class BuildController {
    private final BuildService service;
    @GetMapping("/last")
    public ResponseEntity<Build> findLast() { return new ResponseEntity<>(service.findLast(), HttpStatus.OK); }
    @PostMapping("/")
    public ResponseEntity<Build> add() { return new ResponseEntity<>(service.add(new Build()), HttpStatus.OK); }
}
