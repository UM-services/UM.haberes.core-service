package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.web.mapper;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.Recibo;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ReciboContenido;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.web.dto.ReciboResumenResponse;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.web.dto.ReciboResponse;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.web.dto.ReciboVerificacionPublicaResponse;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.web.dto.ReciboVerificacionResponse;

@Component
public class ReciboDtoMapper {

    public ReciboResponse toResponse(Recibo recibo, ReciboContenido contenido) {
        return new ReciboResponse(recibo.getReciboId(), recibo.getNumero(), recibo.getSecuencia(),
                recibo.getLegajoId(), recibo.getAnho(), recibo.getMes(), recibo.getTipo(),
                recibo.getEstado(), recibo.getFechaEmision(), recibo.getHashContenido(),
                recibo.getCodigoVerificacion(), recibo.getTotalRemunerativo(),
                recibo.getTotalNoRemunerativo(), recibo.getTotalDeduccion(), recibo.getTotalNeto(),
                recibo.getTotalContribuciones(), contenido);
    }

    public ReciboResumenResponse toResumen(Recibo recibo) {
        return new ReciboResumenResponse(recibo.getReciboId(), recibo.getNumero(),
                recibo.getLegajoId(), recibo.getAnho(), recibo.getMes(), recibo.getTipo(),
                recibo.getEstado(), recibo.getFechaEmision(), recibo.getTotalNeto(),
                recibo.getTotalContribuciones(), recibo.getCodigoVerificacion());
    }

    public ReciboVerificacionResponse toVerificacion(Recibo recibo) {
        return new ReciboVerificacionResponse(recibo.getNumero(), recibo.getLegajoId(),
                recibo.getAnho(), recibo.getMes(), recibo.getTipo(), recibo.getEstado(),
                recibo.getTotalNeto(), recibo.getHashContenido());
    }

    public ReciboVerificacionPublicaResponse toVerificacionPublica(Recibo recibo) {
        return new ReciboVerificacionPublicaResponse(recibo.getNumero(), recibo.getAnho(),
                recibo.getMes(), recibo.getTipo(), recibo.getEstado(), recibo.getHashContenido());
    }
}
