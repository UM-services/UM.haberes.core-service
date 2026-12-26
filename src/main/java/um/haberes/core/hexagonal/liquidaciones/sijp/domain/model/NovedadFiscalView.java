package um.haberes.core.hexagonal.liquidaciones.sijp.domain.model;

import java.math.BigDecimal;

public record NovedadFiscalView(Long legajoId, Integer dependenciaId, BigDecimal importe) {
}
