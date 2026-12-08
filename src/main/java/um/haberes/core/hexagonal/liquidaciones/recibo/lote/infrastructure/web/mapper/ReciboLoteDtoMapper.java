package um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.web.mapper;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.persistence.entity.ReciboLoteItemEntity;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.persistence.entity.ReciboLoteJobEntity;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.web.dto.ReciboLoteItemResponse;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.web.dto.ReciboLoteJobResponse;

@Component
public class ReciboLoteDtoMapper {

    public ReciboLoteJobResponse toResponse(ReciboLoteJobEntity job) {
        return new ReciboLoteJobResponse(job.getJobId(), job.getAnho(), job.getMes(), job.getTipo(),
                job.getEstado(), job.getTotal(), job.getProcesados(), job.getEmitidos(),
                job.getErrores(), job.getIniciado(), job.getFinalizado());
    }

    public ReciboLoteItemResponse toResponse(ReciboLoteItemEntity item) {
        return new ReciboLoteItemResponse(item.getLegajoId(), item.getReciboId(),
                item.getEstado(), item.getError());
    }
}
