package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.controller;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.exception.ArchivoAcreditacionJobNoEncontradoException;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.service.ArchivoAcreditacionJobService;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.BancoArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ContenidoArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.InicioArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.dto.ArchivoAcreditacionJobRequest;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.dto.ArchivoAcreditacionJobResponse;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.dto.RechazoAcreditacionResponse;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.mapper.ArchivoAcreditacionDtoMapper;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.mapper.ArchivoAcreditacionJobDtoMapper;
import um.haberes.core.hexagonal.seguridad.infrastructure.security.Identidad;

@RestController
@RequestMapping("/api/haberes/core/acreditacion/archivo/jobs")
@RequiredArgsConstructor
public class ArchivoAcreditacionJobController {

    private final ArchivoAcreditacionJobService jobService;
    private final ArchivoAcreditacionJobDtoMapper jobDtoMapper;
    private final ArchivoAcreditacionDtoMapper archivoDtoMapper;

    @PostMapping("/{banco}")
    public ResponseEntity<ArchivoAcreditacionJobResponse> crear(@PathVariable String banco,
            @Valid @RequestBody ArchivoAcreditacionJobRequest request,
            @RequestAttribute(value = Identidad.ATRIBUTO, required = false) Identidad identidad,
            @RequestHeader(value = "X-Usuario-Legajo", required = false) Long usuarioLegajo,
            @RequestHeader(value = "X-Legajo-Solicitante", required = false) Long usuarioLegajoLegacy,
            @RequestHeader(value = "X-Usuario-Login", required = false) String usuarioLogin) {
        BancoArchivoAcreditacion bancoArchivo = BancoArchivoAcreditacion.fromCodigo(banco);
        Long usuarioId = identidad != null && identidad.legajoId() != null ? identidad.legajoId()
                : usuarioLegajo != null ? usuarioLegajo : usuarioLegajoLegacy;
        InicioArchivoAcreditacionJob inicio = jobService.crear(bancoArchivo, jobDtoMapper.toDomain(request),
                usuarioId, usuarioLogin);
        ArchivoAcreditacionJobResponse body = response(inicio.job());
        if (inicio.iniciado()) {
            return ResponseEntity.accepted().body(body);
        }
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .header("X-Job-Motivo", inicio.motivo() == null ? "" : inicio.motivo())
                .body(body);
    }

    @GetMapping("/{jobId}")
    public ArchivoAcreditacionJobResponse findByJobId(@PathVariable String jobId) {
        return jobService.findById(jobId)
                .map(this::response)
                .orElseThrow(() -> new ArchivoAcreditacionJobNoEncontradoException(jobId));
    }

    @GetMapping("/periodo/{anho}/{mes}/{banco}")
    public List<ArchivoAcreditacionJobResponse> findAllByPeriodo(@PathVariable Integer anho,
            @PathVariable Integer mes, @PathVariable String banco) {
        return jobService.findAllByPeriodo(anho, mes, BancoArchivoAcreditacion.fromCodigo(banco)).stream()
                .map(this::response)
                .toList();
    }

    @GetMapping("/{jobId}/rechazos")
    public List<RechazoAcreditacionResponse> rechazos(@PathVariable String jobId) {
        return jobService.rechazos(jobId).stream()
                .map(archivoDtoMapper::toResponse)
                .toList();
    }

    @GetMapping("/{jobId}/contenido")
    public ResponseEntity<byte[]> contenido(@PathVariable String jobId) {
        ContenidoArchivoAcreditacion contenido = jobService.contenido(jobId);
        String nombre = contenido.nombreArchivo() == null ? jobId + ".txt" : contenido.nombreArchivo();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(nombre, StandardCharsets.UTF_8)
                        .build()
                        .toString())
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(contenido.contenido());
    }

    @PostMapping("/{jobId}/reintentar")
    public ResponseEntity<ArchivoAcreditacionJobResponse> reintentar(@PathVariable String jobId) {
        return ResponseEntity.accepted().body(response(jobService.reintentar(jobId)));
    }

    @PostMapping("/{jobId}/cancelar")
    public ResponseEntity<Void> cancelar(@PathVariable String jobId) {
        jobService.cancelar(jobId);
        return ResponseEntity.noContent().build();
    }

    private ArchivoAcreditacionJobResponse response(ArchivoAcreditacionJob job) {
        return jobDtoMapper.toResponse(job, jobService.contenidoDisponible(job.getJobId()));
    }
}
