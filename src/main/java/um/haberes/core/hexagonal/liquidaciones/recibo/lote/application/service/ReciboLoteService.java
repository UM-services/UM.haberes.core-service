package um.haberes.core.hexagonal.liquidaciones.recibo.lote.application.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.application.service.LiquidacionService;
import um.haberes.core.hexagonal.liquidaciones.recibo.application.exception.ReciboException;
import um.haberes.core.hexagonal.liquidaciones.recibo.application.service.ReciboService;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.Recibo;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.persistence.entity.ReciboLoteItemEntity;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.persistence.entity.ReciboLoteJobEntity;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.persistence.repository.JpaReciboLoteItemRepository;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.persistence.repository.JpaReciboLoteJobRepository;

@Service
@RequiredArgsConstructor
public class ReciboLoteService {

    private final JpaReciboLoteJobRepository jobRepository;
    private final JpaReciboLoteItemRepository itemRepository;
    private final LiquidacionService liquidacionService;
    private final ReciboService reciboService;
    private final ReciboLoteRunner runner;

    @Transactional
    public ReciboLoteJobEntity iniciar(Integer anho, Integer mes, String tipo, List<Long> legajoIds) {
        if (anho == null || mes == null) {
            throw new ReciboException("El período es obligatorio");
        }
        String tipoNormalizado = tipo == null || tipo.isBlank() ? "MENSUAL" : tipo.trim().toUpperCase();
        List<Long> ids = (legajoIds == null || legajoIds.isEmpty())
                ? liquidacionService.getLiquidacionesByPeriodo(anho, mes, 0).stream()
                        .map(liquidacion -> liquidacion.getLegajoId()).distinct().toList()
                : legajoIds.stream().distinct().toList();
        if (ids.isEmpty()) {
            throw new ReciboException("No hay legajos liquidados para el período");
        }
        String jobId = UUID.randomUUID().toString();
        ReciboLoteJobEntity job = new ReciboLoteJobEntity();
        job.setJobId(jobId);
        job.setAnho(anho);
        job.setMes(mes);
        job.setTipo(tipoNormalizado);
        job.setEstado("PENDIENTE");
        job.setTotal(ids.size());
        job.setIniciado(LocalDateTime.now());
        job.setHeartbeat(LocalDateTime.now());
        jobRepository.save(job);

        List<ReciboLoteItemEntity> items = ids.stream().map(legajoId -> {
            ReciboLoteItemEntity item = new ReciboLoteItemEntity();
            item.setJobId(jobId);
            item.setLegajoId(legajoId);
            item.setEstado("PENDIENTE");
            return item;
        }).toList();
        itemRepository.saveAll(items);
        return job;
    }

    @Transactional
    public ReciboLoteJobEntity reintentar(String jobId) {
        ReciboLoteJobEntity job = find(jobId);
        if ("PROCESANDO".equals(job.getEstado())) {
            throw new ReciboException("El lote todavía está en proceso");
        }
        List<ReciboLoteItemEntity> items = itemRepository.findAllByJobIdOrderByLegajoIdAsc(jobId);
        int procesados = 0;
        for (ReciboLoteItemEntity item : items) {
            if ("ERROR".equals(item.getEstado())) {
                item.setEstado("PENDIENTE");
                item.setError(null);
                itemRepository.save(item);
            } else if ("EMITIDO".equals(item.getEstado()) || "EXISTENTE".equals(item.getEstado())) {
                procesados++;
            }
        }
        job.setEstado("PENDIENTE");
        job.setProcesados(procesados);
        job.setErrores(0);
        job.setFinalizado(null);
        job.setHeartbeat(LocalDateTime.now());
        return jobRepository.save(job);
    }

    public ReciboLoteJobEntity find(String jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new ReciboException("No se encontró el lote " + jobId));
    }

    public List<ReciboLoteItemEntity> items(String jobId) {
        return itemRepository.findAllByJobIdOrderByLegajoIdAsc(jobId);
    }

    public List<Recibo> recibos(String jobId) {
        return itemRepository.findAllByJobIdAndReciboIdIsNotNullOrderByLegajoIdAsc(jobId).stream()
                .map(item -> reciboService.find(item.getReciboId()))
                .toList();
    }

    public void procesar(String jobId) {
        runner.procesar(jobId);
    }
}
