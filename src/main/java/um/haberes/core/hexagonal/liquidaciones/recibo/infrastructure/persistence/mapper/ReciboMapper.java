package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.persistence.mapper;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.Recibo;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ReciboEvento;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.persistence.entity.ReciboEntity;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.persistence.entity.ReciboEventoEntity;

@Component
public class ReciboMapper {

    public ReciboEntity toEntity(Recibo domain) {
        if (domain == null) {
            return null;
        }
        ReciboEntity entity = new ReciboEntity();
        entity.setReciboId(domain.getReciboId());
        entity.setNumero(value(domain.getNumero()));
        entity.setSecuencia(domain.getSecuencia() == null ? 0 : domain.getSecuencia());
        entity.setLegajoId(domain.getLegajoId());
        entity.setAnho(domain.getAnho());
        entity.setMes(domain.getMes());
        entity.setTipo(value(domain.getTipo()));
        entity.setEstado(value(domain.getEstado()));
        entity.setFechaEmision(domain.getFechaEmision());
        entity.setHashContenido(value(domain.getHashContenido()));
        entity.setCodigoVerificacion(value(domain.getCodigoVerificacion()));
        entity.setContenidoJson(value(domain.getContenidoJson()));
        entity.setTotalRemunerativo(zero(domain.getTotalRemunerativo()));
        entity.setTotalNoRemunerativo(zero(domain.getTotalNoRemunerativo()));
        entity.setTotalDeduccion(zero(domain.getTotalDeduccion()));
        entity.setTotalNeto(zero(domain.getTotalNeto()));
        entity.setTotalContribuciones(zero(domain.getTotalContribuciones()));
        return entity;
    }

    public Recibo toDomain(ReciboEntity entity) {
        if (entity == null) {
            return null;
        }
        return Recibo.builder()
                .reciboId(entity.getReciboId())
                .numero(entity.getNumero())
                .secuencia(entity.getSecuencia())
                .legajoId(entity.getLegajoId())
                .anho(entity.getAnho())
                .mes(entity.getMes())
                .tipo(entity.getTipo())
                .estado(entity.getEstado())
                .fechaEmision(entity.getFechaEmision())
                .hashContenido(entity.getHashContenido())
                .codigoVerificacion(entity.getCodigoVerificacion())
                .contenidoJson(entity.getContenidoJson())
                .totalRemunerativo(entity.getTotalRemunerativo())
                .totalNoRemunerativo(entity.getTotalNoRemunerativo())
                .totalDeduccion(entity.getTotalDeduccion())
                .totalNeto(entity.getTotalNeto())
                .totalContribuciones(entity.getTotalContribuciones())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

    public ReciboEventoEntity toEntity(ReciboEvento domain) {
        if (domain == null) {
            return null;
        }
        ReciboEventoEntity entity = new ReciboEventoEntity();
        entity.setReciboEventoId(domain.getReciboEventoId());
        entity.setReciboId(domain.getReciboId());
        entity.setEvento(value(domain.getEvento()));
        entity.setUsuarioId(domain.getUsuarioId());
        entity.setFecha(domain.getFecha() == null ? java.time.LocalDateTime.now() : domain.getFecha());
        entity.setIp(value(domain.getIp()));
        entity.setDetalle(value(domain.getDetalle()));
        return entity;
    }

    public ReciboEvento toDomain(ReciboEventoEntity entity) {
        if (entity == null) {
            return null;
        }
        return ReciboEvento.builder()
                .reciboEventoId(entity.getReciboEventoId())
                .reciboId(entity.getReciboId())
                .evento(entity.getEvento())
                .usuarioId(entity.getUsuarioId())
                .fecha(entity.getFecha())
                .ip(entity.getIp())
                .detalle(entity.getDetalle())
                .build();
    }

    private String value(String value) {
        return value == null ? "" : value;
    }

    private BigDecimal zero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
