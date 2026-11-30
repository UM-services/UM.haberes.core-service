package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.service;

import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import um.haberes.core.audit.AuditContext;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.config.ArchivoAcreditacionJobProperties;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionFiltro;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.EstadoArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ProgresoArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.in.GenerarArchivoAcreditacionUseCase;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.ArchivoAcreditacionJobRepository;

/** Ejecuta un job reclamado y persiste el resultado o el error. */
@Component
@RequiredArgsConstructor
@Slf4j
public class ArchivoAcreditacionJobRunner {

    private final ArchivoAcreditacionJobService jobService;
    private final GenerarArchivoAcreditacionUseCase generarArchivoUseCase;
    private final ArchivoAcreditacionJobRepository repository;
    private final PlatformTransactionManager transactionManager;
    private final ArchivoAcreditacionJobProperties properties;

    public void procesar(String jobId) {
        ArchivoAcreditacionJob job = jobService.findById(jobId).orElse(null);
        if (job == null || job.getEstado() != EstadoArchivoAcreditacionJob.EN_PROCESO) {
            return;
        }
        AuditContext.set(new AuditContext.Data(jobId, job.getUsuarioId(), job.getUsuarioLogin(), null,
                "JOB", "/api/haberes/core/acreditacion/archivo/jobs/" + jobId));
        try {
            ProgresoArchivoAcreditacionJob progreso = new ArchivoAcreditacionJobProgressReporter(repository,
                    transactionManager, jobId, properties.getProgresoCadaLegajos());
            ArchivoAcreditacionFiltro filtro = ArchivoAcreditacionFiltro.builder()
                    .anho(job.getAnho())
                    .mes(job.getMes())
                    .fechaPago(job.getFechaPago())
                    .numEnvio(job.getNumEnvio())
                    .salida(job.getSalida())
                    .dependenciaId(job.getDependenciaId())
                    .codigoId(job.getCodigoId())
                    .cci(job.isCci())
                    .individual(false)
                    .build();
            ArchivoAcreditacion archivo = switch (job.getBanco()) {
                case SANTANDER -> generarArchivoUseCase.generarSantander(filtro, progreso);
                case OTROS_BANCOS -> generarArchivoUseCase.generarOtrosBancos(filtro, progreso);
            };
            jobService.completar(jobId, archivo);
        } catch (RuntimeException e) {
            log.error("El job de archivo de acreditación {} falló", jobId, e);
            jobService.error(jobId, mensaje(e));
        } finally {
            AuditContext.clear();
        }
    }

    private static String mensaje(Throwable e) {
        return e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
    }
}
