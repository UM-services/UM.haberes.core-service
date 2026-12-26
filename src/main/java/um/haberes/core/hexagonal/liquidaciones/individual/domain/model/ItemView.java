package um.haberes.core.hexagonal.liquidaciones.individual.domain.model;

import java.math.BigDecimal;

public record ItemView(Long itemId, Integer codigoId, String codigoNombre, BigDecimal importe) {
}
