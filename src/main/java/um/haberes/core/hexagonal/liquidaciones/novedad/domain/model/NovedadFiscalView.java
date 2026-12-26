package um.haberes.core.hexagonal.liquidaciones.novedad.domain.model;

import java.math.BigDecimal;

public record NovedadFiscalView(Long legajoId, Integer dependenciaId, BigDecimal importe) {
}
