package um.haberes.core.hexagonal.liquidaciones.adicional.infrastructure.web.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.adicional.application.exception.AdicionalCursoTablaException;
import um.haberes.core.hexagonal.liquidaciones.adicional.application.service.AdicionalCursoTablaService;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.AdicionalCursoTabla;

@RestController
@RequestMapping("/api/haberes/core/adicionalCursoTabla")
@RequiredArgsConstructor
public class AdicionalCursoTablaController {
    private final AdicionalCursoTablaService service;
    @GetMapping("/")
    public ResponseEntity<List<AdicionalCursoTabla>> findAll() {
        return new ResponseEntity<>(service.findAll(), HttpStatus.OK);
    }
    @GetMapping("/{adicionalCursoTablaId}")
    public ResponseEntity<AdicionalCursoTabla> findByAdicionalCursoTablaId(@PathVariable Long adicionalCursoTablaId) {
        try { return new ResponseEntity<>(service.findByAdicionalCursoTablaId(adicionalCursoTablaId), HttpStatus.OK); }
        catch (AdicionalCursoTablaException e) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage()); }
    }
}
