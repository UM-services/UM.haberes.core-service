package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.function.Consumer;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import lombok.extern.slf4j.Slf4j;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.EtapaArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ProgresoArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.ArchivoAcreditacionJobRepository;

/**
 * Reporta el avance del job en una transacción aparte (REQUIRES_NEW). Un fallo al actualizar el
 * progreso no debe romper la generación del archivo.
 */
@Slf4j
public class ArchivoAcreditacionJobProgressReporter implements ProgresoArchivoAcreditacionJob {

    private final ArchivoAcreditacionJobRepository repository;
    private final TransactionTemplate transaction;
    private final String jobId;
    private final int cadaLegajos;

    public ArchivoAcreditacionJobProgressReporter(ArchivoAcreditacionJobRepository repository,
            PlatformTransactionManager transactionManager, String jobId, int cadaLegajos) {
        this.repository = repository;
        this.jobId = jobId;
        this.cadaLegajos = Math.max(1, cadaLegajos);
        this.transaction = new TransactionTemplate(transactionManager);
        this.transaction.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    @Override
    public void iniciar(int totalLegajos) {
        actualizar(job -> {
            job.setTotalLegajos(Math.max(0, totalLegajos));
            job.setProcesados(0);
        });
    }

    @Override
    public void avanzar(int procesados, int totalLegajos) {
        if (procesados <= 0) {
            return;
        }
        if (procesados % cadaLegajos != 0 && procesados < totalLegajos) {
            return;
        }
        actualizar(job -> {
            job.setProcesados(Math.max(0, procesados));
            if (totalLegajos > 0) {
                job.setTotalLegajos(totalLegajos);
            }
        });
    }

    @Override
    public void etapa(EtapaArchivoAcreditacionJob etapa) {
        actualizar(job -> job.setEtapa(etapa));
    }

    @Override
    public void heartbeat() {
        actualizar(job -> {
        });
    }

    private void actualizar(Consumer<ArchivoAcreditacionJob> cambio) {
        try {
            transaction.executeWithoutResult(status -> repository.findById(jobId).ifPresent(job -> {
                cambio.accept(job);
                job.setHeartbeat(LocalDateTime.now(ZoneOffset.UTC));
                repository.save(job);
            }));
        } catch (RuntimeException e) {
            log.warn("No se pudo actualizar el progreso del job {}: {}", jobId, e.getMessage());
        }
    }
}
