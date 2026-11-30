package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.job;

import java.util.Optional;
import java.util.concurrent.Semaphore;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.config.ArchivoAcreditacionJobProperties;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.service.ArchivoAcreditacionJobRunner;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.service.ArchivoAcreditacionJobService;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionJob;

/**
 * Dispatcher del job de archivo de acreditación: reclama un PENDIENTE y lo ejecuta en un hilo
 * propio. Un solo job a la vez evita que dos generaciones del mismo período se pisen.
 */
@Component
@Slf4j
public class ArchivoAcreditacionJobWorker {

    private final ArchivoAcreditacionJobService jobService;
    private final ArchivoAcreditacionJobRunner runner;
    private final ArchivoAcreditacionJobProperties properties;
    private final TaskExecutor executor;

    private final Semaphore slots = new Semaphore(1);

    public ArchivoAcreditacionJobWorker(ArchivoAcreditacionJobService jobService,
            ArchivoAcreditacionJobRunner runner, ArchivoAcreditacionJobProperties properties,
            @Qualifier("acreditacionArchivoExecutor") TaskExecutor executor) {
        this.jobService = jobService;
        this.runner = runner;
        this.properties = properties;
        this.executor = executor;
    }

    @Scheduled(fixedDelayString = "${haberes.acreditacion-archivo.job.delay-ms:5000}")
    public void despachar() {
        if (!slots.tryAcquire()) {
            return;
        }
        try {
            Optional<ArchivoAcreditacionJob> reclamado = jobService.reclamarSiguiente();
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
                        log.error("El job de archivo de acreditación {} terminó con error de infraestructura",
                                jobId, e);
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
            log.error("No se pudo reclamar el próximo job de archivo de acreditación", e);
        }
    }

    @Scheduled(fixedDelayString = "${haberes.acreditacion-archivo.job.recovery-delay-ms:300000}")
    public void recuperarVencidos() {
        try {
            int recuperados = jobService.recuperarVencidos(properties.getStaleMinutes());
            if (recuperados > 0) {
                log.warn("Archivo de acreditación: {} job(s) marcados ERROR por heartbeat vencido", recuperados);
            }
        } catch (RuntimeException e) {
            log.error("Archivo de acreditación: error al recuperar jobs vencidos", e);
        }
    }

    @Scheduled(cron = "0 30 4 * * *")
    public void purgar() {
        try {
            int purgados = jobService.purgar(properties.getRetencionContenidoDias(), properties.getRetencionJobDias());
            if (purgados > 0) {
                log.info("Archivo de acreditación: {} job(s) finalizados purgados", purgados);
            }
        } catch (RuntimeException e) {
            log.error("Archivo de acreditación: error al purgar jobs finalizados", e);
        }
    }
}
