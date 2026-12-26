package um.haberes.core.hexagonal.liquidaciones.anotador.infrastructure.web.controller;

import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.haberes.core.hexagonal.liquidaciones.anotador.application.exception.AnotadorException;
import um.haberes.core.hexagonal.liquidaciones.anotador.application.service.AnotadorService;
import um.haberes.core.hexagonal.liquidaciones.anotador.domain.model.Anotador;
import um.haberes.core.util.ClientIpResolver;

@RestController
@RequestMapping("/api/haberes/core/anotador")
@RequiredArgsConstructor
public class AnotadorController {
    private final AnotadorService service;
    private final ClientIpResolver clientIpResolver;

    @GetMapping("/legajo/{legajoId}")
    public ResponseEntity<List<Anotador>> findAllByLegajo(@PathVariable Long legajoId) {
        return new ResponseEntity<>(service.findAllByLegajo(legajoId), HttpStatus.OK);
    }
    @GetMapping("/pendiente/{anho}/{mes}")
    public ResponseEntity<List<Anotador>> findPendientes(@PathVariable Integer anho, @PathVariable Integer mes) {
        return new ResponseEntity<>(service.findPendientes(anho, mes), HttpStatus.OK);
    }
    @GetMapping("/pendientefiltro/{anho}/{mes}/{filtro}")
    public ResponseEntity<List<Anotador>> findPendientesByFiltro(@PathVariable Integer anho, @PathVariable Integer mes,
            @PathVariable String filtro) {
        return new ResponseEntity<>(service.findPendientesFiltro(anho, mes, filtro), HttpStatus.OK);
    }
    @GetMapping("/pendientefacultad/{facultadId}/{anho}/{mes}")
    public ResponseEntity<List<Anotador>> findPendientesByFacultad(@PathVariable Integer facultadId,
            @PathVariable Integer anho, @PathVariable Integer mes) {
        return new ResponseEntity<>(service.findPendientesByFacultad(facultadId, anho, mes), HttpStatus.OK);
    }
    @GetMapping("/revisado/{anho}/{mes}")
    public ResponseEntity<List<Anotador>> findRevisados(@PathVariable Integer anho, @PathVariable Integer mes) {
        return new ResponseEntity<>(service.findRevisados(anho, mes), HttpStatus.OK);
    }
    @GetMapping("/revisadofiltro/{anho}/{mes}/{filtro}")
    public ResponseEntity<List<Anotador>> findRevisadosByFiltro(@PathVariable Integer anho, @PathVariable Integer mes,
            @PathVariable String filtro) {
        return new ResponseEntity<>(service.findRevisadosFiltro(anho, mes, filtro), HttpStatus.OK);
    }
    @GetMapping("/revisadofacultad/{facultadId}/{anho}/{mes}")
    public ResponseEntity<List<Anotador>> findRevisadosByFacultad(@PathVariable Integer facultadId,
            @PathVariable Integer anho, @PathVariable Integer mes) {
        return new ResponseEntity<>(service.findRevisadosByFacultad(facultadId, anho, mes), HttpStatus.OK);
    }
    @GetMapping("/autorizadofacultad/{facultadId}/{anho}/{mes}")
    public ResponseEntity<List<Anotador>> findAutorizadosByFacultad(@PathVariable Integer facultadId,
            @PathVariable Integer anho, @PathVariable Integer mes) {
        return new ResponseEntity<>(service.findAutorizadosByFacultad(facultadId, anho, mes), HttpStatus.OK);
    }
    @GetMapping("/rechazadofacultad/{facultadId}/{anho}/{mes}")
    public ResponseEntity<List<Anotador>> findRechazadosByFacultad(@PathVariable Integer facultadId,
            @PathVariable Integer anho, @PathVariable Integer mes) {
        return new ResponseEntity<>(service.findRechazadosByFacultad(facultadId, anho, mes), HttpStatus.OK);
    }
    @GetMapping("/{anotadorId}")
    public ResponseEntity<Anotador> findByAnotadorId(@PathVariable Long anotadorId) {
        try {
            return new ResponseEntity<>(service.findByAnotadorId(anotadorId), HttpStatus.OK);
        } catch (AnotadorException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
    @PostMapping("/")
    public ResponseEntity<Anotador> add(@RequestBody Anotador anotador) {
        return new ResponseEntity<>(service.add(anotador), HttpStatus.OK);
    }
    @PutMapping("/{anotadorId}")
    public ResponseEntity<Anotador> update(@RequestBody Anotador anotador, @PathVariable Long anotadorId) {
        return new ResponseEntity<>(service.update(anotador, anotadorId), HttpStatus.OK);
    }
    @PostMapping("/visar/{anotadorId}")
    public ResponseEntity<Void> visar(@PathVariable Long anotadorId, @RequestBody VisarRequest request,
            HttpServletRequest httpRequest) {
        String respuesta = request != null && request.respuesta() != null ? request.respuesta().trim() : "";
        if (respuesta.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta RESPUESTA");
        }
        try {
            service.visar(anotadorId, request.autorizado(), respuesta, clientIpResolver.resolve(httpRequest));
        } catch (AnotadorException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
    public record VisarRequest(boolean autorizado, String respuesta) { }
}
