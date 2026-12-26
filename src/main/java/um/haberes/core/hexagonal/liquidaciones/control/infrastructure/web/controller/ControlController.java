package um.haberes.core.hexagonal.liquidaciones.control.infrastructure.web.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.control.application.exception.ControlException;
import um.haberes.core.hexagonal.liquidaciones.control.application.exception.ControlOrigenException;
import um.haberes.core.hexagonal.liquidaciones.control.application.exception.ControlYaExisteException;
import um.haberes.core.hexagonal.liquidaciones.control.application.service.ControlService;
import um.haberes.core.hexagonal.liquidaciones.control.domain.model.Control;

@RestController
@RequestMapping("/api/haberes/core/control")
@RequiredArgsConstructor
public class ControlController {
    private final ControlService service;

    @GetMapping("/periodo/{anho}/{mes}")
    public ResponseEntity<Control> findByPeriodo(@PathVariable Integer anho, @PathVariable Integer mes) {
        try {
            return new ResponseEntity<>(service.findByPeriodo(anho, mes), HttpStatus.OK);
        } catch (ControlException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @PostMapping("/")
    public ResponseEntity<Control> add(@RequestBody Control control) {
        return new ResponseEntity<>(service.add(control), HttpStatus.OK);
    }

    @PutMapping("/{controlId}")
    public ResponseEntity<Control> update(@RequestBody Control control, @PathVariable Long controlId) {
        return new ResponseEntity<>(service.update(control, controlId), HttpStatus.OK);
    }

    @GetMapping("/periodo/{anho}/{mes}/opcional")
    public ResponseEntity<Control> findByPeriodoOpcional(@PathVariable Integer anho, @PathVariable Integer mes) {
        return new ResponseEntity<>(service.findByPeriodoOpcional(anho, mes).orElse(null), HttpStatus.OK);
    }

    @PostMapping("/copiar/{anho}/{mes}")
    public ResponseEntity<Control> copiarPeriodo(@PathVariable Integer anho, @PathVariable Integer mes) {
        return new ResponseEntity<>(service.copiarPeriodo(anho, mes), HttpStatus.OK);
    }

    @ExceptionHandler(ControlYaExisteException.class)
    public ResponseEntity<ProblemDetail> handleControlYaExiste(ControlYaExisteException e) {
        return new ResponseEntity<>(ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage()),
                HttpStatus.CONFLICT);
    }

    @ExceptionHandler(ControlOrigenException.class)
    public ResponseEntity<ProblemDetail> handleControlOrigen(ControlOrigenException e) {
        return new ResponseEntity<>(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage()),
                HttpStatus.NOT_FOUND);
    }
}
