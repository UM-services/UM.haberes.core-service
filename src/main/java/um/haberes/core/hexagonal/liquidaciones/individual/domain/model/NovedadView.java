package um.haberes.core.hexagonal.liquidaciones.individual.domain.model;

import java.math.BigDecimal;

public record NovedadView(Long novedadId, Integer codigoId, String codigoNombre, BigDecimal importe,
                          String value, String observaciones, Integer dependenciaId) {
}
