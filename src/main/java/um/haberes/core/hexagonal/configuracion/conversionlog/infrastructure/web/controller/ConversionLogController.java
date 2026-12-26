package um.haberes.core.hexagonal.configuracion.conversionlog.infrastructure.web.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.configuracion.conversionlog.application.service.ConversionLogService;
import um.haberes.core.hexagonal.configuracion.conversionlog.domain.model.ConversionLog;

@RestController
@RequestMapping("/api/haberes/core/conversionlog")
@RequiredArgsConstructor
public class ConversionLogController {
    private final ConversionLogService service;
    @GetMapping("/")
    public ResponseEntity<List<ConversionLog>> findAll() { return new ResponseEntity<>(service.findAll(), HttpStatus.OK); }
    @PostMapping("/")
    public ResponseEntity<ConversionLog> add(@RequestBody ConversionLog conversion) {
        return new ResponseEntity<>(service.add(conversion), HttpStatus.OK);
    }
}
