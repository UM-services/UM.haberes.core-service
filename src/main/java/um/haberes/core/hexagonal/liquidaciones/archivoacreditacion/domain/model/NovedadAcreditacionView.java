package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model;

import java.math.BigDecimal;

public record NovedadAcreditacionView(Long legajoId, BigDecimal importe) {
}
