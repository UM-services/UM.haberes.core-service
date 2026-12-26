package um.haberes.core.hexagonal.cursos.lectivo.infrastructure.web.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.cursos.lectivo.application.service.LectivoService;
import um.haberes.core.hexagonal.cursos.lectivo.domain.model.Lectivo;

@RestController
@RequestMapping("/api/haberes/core/lectivo")
@RequiredArgsConstructor
public class LectivoController {
    private final LectivoService service;
    @GetMapping("/") public ResponseEntity<List<Lectivo>> findAll() { return new ResponseEntity<>(service.findAll(), HttpStatus.OK); }
    @GetMapping("/reverse") public ResponseEntity<List<Lectivo>> findAllReverse() { return new ResponseEntity<>(service.findAllReverse(), HttpStatus.OK); }
    @GetMapping("/{lectivoId}") public ResponseEntity<Lectivo> findByLectivoId(@PathVariable Integer lectivoId) {
        return new ResponseEntity<>(service.findByLectivoId(lectivoId), HttpStatus.OK);
    }
    @PutMapping("/saveall") public ResponseEntity<List<Lectivo>> saveAll(@RequestBody List<Lectivo> lectivos) {
        return new ResponseEntity<>(service.saveAll(lectivos), HttpStatus.OK);
    }
}
