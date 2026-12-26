package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model;

import java.math.BigDecimal;

public record ItemAcreditacionView(Long legajoId, Integer codigoId, BigDecimal importe) {
}
