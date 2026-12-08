package um.haberes.core.hexagonal.liquidaciones.recibo.lote.application.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import um.haberes.core.hexagonal.liquidaciones.recibo.application.service.ReciboService;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.Recibo;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.persistence.entity.ReciboLoteItemEntity;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.persistence.entity.ReciboLoteJobEntity;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.persistence.repository.JpaReciboLoteItemRepository;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.persistence.repository.JpaReciboLoteJobRepository;

/**
 * Procesa un lote de recibos en segundo plano.
 *
 * <p>Es un bean separado de {@link ReciboLoteService} porque {@code @Async} no se aplica en
 * llamadas internas. Cada legajo se emite en su propia transacción; un error no aborta el lote.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ReciboLoteRunner {

    private final JpaReciboLoteJobRepository jobRepository;
    private final JpaReciboLoteItemRepository itemRepository;
    private final ReciboService reciboService;

    @Async
    public void procesar(String jobId) {
        ReciboLoteJobEntity job = jobRepository.findById(jobId).orElse(null);
        if (job == null) {
            log.warn("Lote de recibos inexistente: {}", jobId);
            return;
        }
        job.setEstado("PROCESANDO");
        job.setHeartbeat(LocalDateTime.now());
        jobRepository.save(job);

        List<ReciboLoteItemEntity> items = itemRepository.findAllByJobIdOrderByLegajoIdAsc(jobId);
        for (ReciboLoteItemEntity item : items) {
            if (!"PENDIENTE".equals(item.getEstado())) {
                continue;
            }
            try {
                Recibo existente = reciboService.findByLegajo(item.getLegajoId(), job.getAnho(), job.getMes())
                        .stream()
                        .filter(recibo -> "EMITIDO".equals(recibo.getEstado())
                                && job.getTipo().equals(recibo.getTipo()))
                        .findFirst().orElse(null);
                if (existente != null) {
                    item.setReciboId(existente.getReciboId());
                    item.setEstado("EXISTENTE");
                } else {
                    Recibo recibo = reciboService.emitir(item.getLegajoId(), job.getAnho(),
                            job.getMes(), job.getTipo());
                    item.setReciboId(recibo.getReciboId());
                    item.setEstado("EMITIDO");
                }
                job.setEmitidos(job.getEmitidos() + 1);
            } catch (Exception e) {
                item.setEstado("ERROR");
                item.setError(recortar(e.getMessage()));
                job.setErrores(job.getErrores() + 1);
                log.warn("Error emitiendo recibo del legajo {} en lote {}: {}",
                        item.getLegajoId(), jobId, e.getMessage());
            }
            job.setProcesados(job.getProcesados() + 1);
            job.setHeartbeat(LocalDateTime.now());
            itemRepository.save(item);
            jobRepository.save(job);
        }

        job.setEstado(job.getErrores() > 0 ? "COMPLETADO_CON_ERRORES" : "COMPLETADO");
        job.setFinalizado(LocalDateTime.now());
        job.setHeartbeat(LocalDateTime.now());
        jobRepository.save(job);
    }

    private String recortar(String mensaje) {
        if (mensaje == null) {
            return "Error desconocido";
        }
        return mensaje.length() <= 500 ? mensaje : mensaje.substring(0, 500);
    }
}
