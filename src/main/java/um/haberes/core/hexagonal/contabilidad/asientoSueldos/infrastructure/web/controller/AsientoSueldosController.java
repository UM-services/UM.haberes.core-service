package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import um.haberes.core.audit.AuditContext;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.exception.AsientoSueldosException;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service.AsientoSueldosJobService;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosJob;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.DatosAsientoSueldos;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.InicioAsientoSueldosJob;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in.GenerarAsientoSueldosUseCase;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in.GetAsientoSueldosPeriodoUseCase;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in.LimpiarAsientoSueldosUseCase;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in.ProponerAsientoSueldosUseCase;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.AsientoSueldosJobRequest;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.AsientoSueldosJobResponse;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.AsientoSueldosPeriodoResponse;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.AsientoSueldosPropuestaRequest;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.AsientoSueldosPropuestaResponse;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.AsientoSueldosResultadoResponse;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.GenerarAsientoSueldosRequest;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.InicioAsientoSueldosJobResponse;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.mapper.AsientoSueldosDtoMapper;

/**
 * Imputación masiva de haberes (migración de {@code frmAsiento.frm} de bonos.vb6).
 *
 * <p>La autorización se aplica en el frontend de haberes
 * ({@code contabilidad.imputacion_masiva.generar}); haberes-core no tiene un PEP de permisos.</p>
 */
@RestController
@RequestMapping("/api/haberes/core/contable/asientoSueldos")
@RequiredArgsConstructor
public class AsientoSueldosController {

    private final ProponerAsientoSueldosUseCase proponer;
    private final GenerarAsientoSueldosUseCase generar;
    private final LimpiarAsientoSueldosUseCase limpiar;
    private final GetAsientoSueldosPeriodoUseCase periodo;
    private final AsientoSueldosJobService jobs;
    private final AsientoSueldosDtoMapper mapper;

    @ExceptionHandler(AsientoSueldosException.class)
    public ResponseEntity<Map<String, Object>> error(AsientoSueldosException ex) {
        return ResponseEntity.status(ex.getCodigo().status()).body(Map.of(
                "status", ex.getCodigo().status().value(),
                "error", ex.getCodigo().name(),
                "message", ex.getMessage()));
    }

    @GetMapping("/periodo/{anho}/{mes}")
    public ResponseEntity<AsientoSueldosPeriodoResponse> periodo(@PathVariable Integer anho,
            @PathVariable Integer mes) {
        return ResponseEntity.ok(mapper.toResponse(periodo.getPeriodo(anho, mes)));
    }

    @PostMapping("/preview")
    public ResponseEntity<AsientoSueldosPropuestaResponse> preview(
            @RequestBody AsientoSueldosPropuestaRequest request) {
        return ResponseEntity.ok(mapper.toResponse(proponer.proponer(request.anho(), request.mes(),
                request.sueldosAjustado(), mapper.toLineas(request.lineasManuales()))));
    }

    @PostMapping
    public ResponseEntity<AsientoSueldosResultadoResponse> generar(
            @RequestBody GenerarAsientoSueldosRequest request) {
        return ResponseEntity.ok(mapper.toResponse(generar.generar(new DatosAsientoSueldos(
                request.anho(), request.mes(), request.numero(), request.concepto(),
                request.sueldosOriginal(), request.sueldosAjustado(), request.contribucionesPatronales(),
                mapper.toLineas(request.lineas())))));
    }

    @DeleteMapping("/{anho}/{mes}")
    public ResponseEntity<Void> borrarAsiento(@PathVariable Integer anho, @PathVariable Integer mes) {
        limpiar.borrarAsiento(anho, mes);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/imputaciones/{anho}/{mes}")
    public ResponseEntity<Void> borrarImputaciones(@PathVariable Integer anho, @PathVariable Integer mes) {
        limpiar.borrarImputaciones(anho, mes);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/individuales")
    public ResponseEntity<InicioAsientoSueldosJobResponse> crearJob(
            @RequestBody AsientoSueldosJobRequest request) {
        InicioAsientoSueldosJob inicio = jobs.crear(request.anho(), request.mes(), AuditContext.actorId(),
                AuditContext.actorLogin());
        if (!inicio.iniciado()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .header("X-Job-Motivo", inicio.motivo())
                    .body(mapper.toResponse(inicio, List.of()));
        }
        return ResponseEntity.accepted().body(mapper.toResponse(inicio, List.of()));
    }

    @GetMapping("/individuales/jobs/{jobId}")
    public ResponseEntity<AsientoSueldosJobResponse> job(@PathVariable String jobId) {
        AsientoSueldosJob job = jobs.findById(jobId)
                .orElseThrow(() -> new AsientoSueldosException(
                        AsientoSueldosException.Codigo.JOB_ESTADO, "Job inexistente " + jobId));
        return ResponseEntity.ok(mapper.toResponse(job, jobs.errores(jobId)));
    }

    @GetMapping("/individuales/jobs/periodo/{anho}/{mes}")
    public ResponseEntity<List<AsientoSueldosJobResponse>> jobsByPeriodo(@PathVariable Integer anho,
            @PathVariable Integer mes) {
        return ResponseEntity.ok(jobs.findAllByPeriodo(anho, mes).stream()
                .map(job -> mapper.toResponse(job, jobs.errores(job.getJobId())))
                .toList());
    }

    @PostMapping("/individuales/jobs/{jobId}/reintentar")
    public ResponseEntity<AsientoSueldosJobResponse> reintentar(@PathVariable String jobId) {
        return ResponseEntity.accepted().body(mapper.toResponse(jobs.reintentar(jobId), List.of()));
    }

    @PostMapping("/individuales/jobs/{jobId}/cancelar")
    public ResponseEntity<Void> cancelar(@PathVariable String jobId) {
        jobs.cancelar(jobId);
        return ResponseEntity.noContent().build();
    }
}
