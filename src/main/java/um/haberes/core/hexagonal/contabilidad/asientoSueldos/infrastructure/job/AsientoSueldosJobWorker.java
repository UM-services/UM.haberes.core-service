package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.job;

import java.util.Optional;
import java.util.concurrent.Semaphore;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.config.AsientoSueldosJobProperties;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service.AsientoSueldosJobRunner;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.application.service.AsientoSueldosJobService;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosJob;

/**
 * Dispatcher del job de imputaciones individuales: reclama un PENDIENTE y lo ejecuta en un hilo
 * propio. Un solo job a la vez.
 */
@Component
@Slf4j
public class AsientoSueldosJobWorker {

    private final AsientoSueldosJobService jobService;
    private final AsientoSueldosJobRunner runner;
    private final AsientoSueldosJobProperties properties;
    private final TaskExecutor executor;

    private final Semaphore slots = new Semaphore(1);

    public AsientoSueldosJobWorker(AsientoSueldosJobService jobService, AsientoSueldosJobRunner runner,
            AsientoSueldosJobProperties properties,
            @Qualifier("asientoSueldosExecutor") TaskExecutor executor) {
        this.jobService = jobService;
        this.runner = runner;
        this.properties = properties;
        this.executor = executor;
    }

    @Scheduled(fixedDelayString = "${haberes.asiento-sueldos.job.delay-ms:5000}")
    public void despachar() {
        if (!slots.tryAcquire()) {
            return;
        }
        try {
            Optional<AsientoSueldosJob> reclamado = jobService.reclamarSiguiente();
            if (reclamado.isEmpty()) {
                slots.release();
                return;
            }
            String jobId = reclamado.get().getJobId();
            try {
                executor.execute(() -> {
                    try {
                        runner.procesar(jobId);
                    } catch (RuntimeException e) {
                        log.error("El job {} terminó con error de infraestructura", jobId, e);
                        jobService.error(jobId, "Error de infraestructura: " + e.getMessage());
                    } finally {
                        slots.release();
                    }
                });
            } catch (RuntimeException e) {
                jobService.error(jobId, "No se pudo despachar el job: " + e.getMessage());
                slots.release();
            }
        } catch (RuntimeException e) {
            slots.release();
            log.error("No se pudo reclamar el próximo job de imputaciones individuales", e);
        }
    }

    @Scheduled(fixedDelayString = "${haberes.asiento-sueldos.job.recovery-delay-ms:300000}")
    public void recuperarVencidos() {
        try {
            int recuperados = jobService.recuperarVencidos(properties.getStaleMinutes());
            if (recuperados > 0) {
                log.warn("Imputaciones individuales: {} job(s) marcados ERROR por heartbeat vencido",
                        recuperados);
            }
        } catch (RuntimeException e) {
            log.error("Imputaciones individuales: error al recuperar jobs vencidos", e);
        }
    }

    @Scheduled(cron = "0 35 4 * * *")
    public void purgar() {
        try {
            int purgados = jobService.purgar(properties.getRetencionJobDias());
            if (purgados > 0) {
                log.info("Imputaciones individuales: {} job(s) finalizados purgados", purgados);
            }
        } catch (RuntimeException e) {
            log.error("Imputaciones individuales: error al purgar jobs finalizados", e);
        }
    }
}
