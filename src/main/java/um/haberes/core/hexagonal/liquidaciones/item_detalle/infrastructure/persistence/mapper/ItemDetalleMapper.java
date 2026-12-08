package um.haberes.core.hexagonal.liquidaciones.item_detalle.infrastructure.persistence.mapper;

import java.math.BigDecimal;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.model.ItemDetalle;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.infrastructure.persistence.entity.ItemDetalleEntity;

@Component
public class ItemDetalleMapper {

    public ItemDetalleEntity toEntity(ItemDetalle domain) {
        if (domain == null) {
            return null;
        }
        ItemDetalleEntity entity = new ItemDetalleEntity();
        entity.setItemDetalleId(domain.getItemDetalleId());
        entity.setLegajoId(domain.getLegajoId());
        entity.setAnho(domain.getAnho());
        entity.setMes(domain.getMes());
        entity.setCodigoId(domain.getCodigoId());
        entity.setCantidad(zero(domain.getCantidad(), BigDecimal.ONE));
        entity.setUnidad(value(domain.getUnidad(), "U"));
        entity.setBaseCalculo(zero(domain.getBaseCalculo(), BigDecimal.ZERO));
        entity.setPorcentaje(domain.getPorcentaje());
        entity.setOrigen(value(domain.getOrigen(), "ITEM"));
        entity.setOrden(domain.getOrden() == null ? 0 : domain.getOrden());
        entity.setObservacion(value(domain.getObservacion(), ""));
        return entity;
    }

    public ItemDetalle toDomain(ItemDetalleEntity entity) {
        if (entity == null) {
            return null;
        }
        return ItemDetalle.builder()
                .itemDetalleId(entity.getItemDetalleId())
                .legajoId(entity.getLegajoId())
                .anho(entity.getAnho())
                .mes(entity.getMes())
                .codigoId(entity.getCodigoId())
                .cantidad(zero(entity.getCantidad(), BigDecimal.ONE))
                .unidad(value(entity.getUnidad(), "U"))
                .baseCalculo(zero(entity.getBaseCalculo(), BigDecimal.ZERO))
                .porcentaje(entity.getPorcentaje())
                .origen(value(entity.getOrigen(), "ITEM"))
                .orden(entity.getOrden() == null ? 0 : entity.getOrden())
                .observacion(value(entity.getObservacion(), ""))
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

    private BigDecimal zero(BigDecimal value, BigDecimal defaultValue) {
        return value == null ? defaultValue : value;
    }

    private String value(String value, String defaultValue) {
        return value == null ? defaultValue : value;
    }
}
