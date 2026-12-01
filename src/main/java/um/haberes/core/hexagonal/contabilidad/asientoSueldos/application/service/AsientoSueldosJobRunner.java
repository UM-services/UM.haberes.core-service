package um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import um.haberes.core.audit.AuditContext;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.config.AsientoSueldosJobProperties;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosJob;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.ErrorAsientoSueldos;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.EstadoAsientoSueldosJob;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.EtapaAsientoSueldosJob;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in.LimpiarAsientoSueldosUseCase;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.out.AsientoSueldosJobRepository;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.application.service.LiquidacionService;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion;
import um.haberes.core.service.facade.ContableService;

/**
 * Ejecuta el job de generación de imputaciones individuales.
 *
 * <p>Paridad con {@code frmAsiento.cmdGenerarIndividuales}: limpia las imputaciones del período,
 * borra las diferencias y vuelve a generar cada legajo acreditado. Los errores por legajo se
 * acumulan y no abortan el resto.</p>
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AsientoSueldosJobRunner {

    private final AsientoSueldosJobService jobService;
    private final AsientoSueldosJobRepository repository;
    private final AsientoSueldosJobProperties properties;
    private final PlatformTransactionManager transactionManager;
    private final LimpiarAsientoSueldosUseCase limpiar;
    private final LiquidacionService liquidacionService;
    private final ContableService contableService;

    public void procesar(String jobId) {
        AsientoSueldosJob job = jobService.findById(jobId).orElse(null);
        if (job == null || job.getEstado() != EstadoAsientoSueldosJob.EN_PROCESO) {
            return;
        }
        AuditContext.set(new AuditContext.Data(jobId, job.getUsuarioId(), job.getUsuarioLogin(), null,
                "JOB", "/api/haberes/core/contable/asientoSueldos/individuales"));
        try {
            AsientoSueldosJobProgressReporter progreso = new AsientoSueldosJobProgressReporter(repository,
                    transactionManager, jobId, properties.getProgresoCadaLegajos());
            progreso.etapa(EtapaAsientoSueldosJob.LIMPIANDO);
            int diferencias = limpiar.borrarImputaciones(job.getAnho(), job.getMes());
            log.info("Job {}: {} diferencias eliminadas antes de regenerar", jobId, diferencias);

            List<Liquidacion> liquidaciones = liquidacionService
                    .getLiquidacionesByAcreditado(job.getAnho(), job.getMes());
            progreso.iniciar(liquidaciones.size());
            progreso.etapa(EtapaAsientoSueldosJob.GENERANDO);

            List<ErrorAsientoSueldos> errores = new ArrayList<>();
            int procesados = 0;
            for (Liquidacion liquidacion : liquidaciones) {
                try {
                    contableService.generateByLegajo(liquidacion.getLegajoId(), liquidacion.getAnho(),
                            liquidacion.getMes());
                } catch (RuntimeException e) {
                    log.warn("Job {}: falló el legajo {}", jobId, liquidacion.getLegajoId(), e);
                    errores.add(new ErrorAsientoSueldos(liquidacion.getLegajoId(), mensaje(e)));
                }
                procesados++;
                progreso.avanzar(procesados, liquidaciones.size());
            }
            progreso.etapa(EtapaAsientoSueldosJob.FINALIZANDO);
            jobService.completar(jobId, errores);
            if (!errores.isEmpty()) {
                log.warn("Job {} completado con {} legajos con error", jobId, errores.size());
            }
        } catch (RuntimeException e) {
            log.error("El job de imputaciones individuales {} falló", jobId, e);
            jobService.error(jobId, mensaje(e));
        } finally {
            AuditContext.clear();
        }
    }

    private static String mensaje(Throwable e) {
        return e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
    }
}
