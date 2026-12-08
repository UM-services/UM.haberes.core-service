package um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ControlContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.RubroContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.TipoContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.persistence.entity.ControlContribucionEntity;

@Component
public class ControlContribucionMapper {

    public ControlContribucionEntity toEntity(ControlContribucion domain) {
        if (domain == null) {
            return null;
        }
        ControlContribucionEntity entity = new ControlContribucionEntity();
        entity.setControlContribucionId(domain.getControlContribucionId());
        entity.setAnho(value(domain.getAnho()));
        entity.setMes(value(domain.getMes()));
        entity.setCodigo(value(domain.getCodigo()));
        entity.setNombre(value(domain.getNombre()));
        entity.setBaseAfip(domain.getBaseAfip());
        entity.setTasa(zero(domain.getTasa()));
        entity.setImporteFijo(zero(domain.getImporteFijo()));
        entity.setTipo(domain.getTipo() == null ? TipoContribucion.LEGAL : domain.getTipo());
        entity.setRubro(domain.getRubro() == null ? RubroContribucion.OTRO : domain.getRubro());
        entity.setOrden(domain.getOrden() == null ? 0 : domain.getOrden());
        entity.setActivo(domain.getActivo() == null ? (byte) 1 : domain.getActivo());
        entity.setObservacion(value(domain.getObservacion()));
        return entity;
    }

    public ControlContribucion toDomain(ControlContribucionEntity entity) {
        if (entity == null) {
            return null;
        }
        return ControlContribucion.builder()
                .controlContribucionId(entity.getControlContribucionId())
                .anho(entity.getAnho())
                .mes(entity.getMes())
                .codigo(value(entity.getCodigo()))
                .nombre(value(entity.getNombre()))
                .baseAfip(entity.getBaseAfip())
                .tasa(zero(entity.getTasa()))
                .importeFijo(zero(entity.getImporteFijo()))
                .tipo(entity.getTipo() == null ? TipoContribucion.LEGAL : entity.getTipo())
                .rubro(entity.getRubro() == null ? RubroContribucion.OTRO : entity.getRubro())
                .orden(entity.getOrden() == null ? 0 : entity.getOrden())
                .activo(entity.getActivo() == null ? (byte) 1 : entity.getActivo())
                .observacion(value(entity.getObservacion()))
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

    private Integer value(Integer value) {
        return value == null ? 0 : value;
    }

    private String value(String value) {
        return value == null ? "" : value;
    }

    private java.math.BigDecimal zero(java.math.BigDecimal value) {
        return value == null ? java.math.BigDecimal.ZERO : value;
    }
}
