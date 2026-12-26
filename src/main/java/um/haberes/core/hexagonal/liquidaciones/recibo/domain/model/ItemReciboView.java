package um.haberes.core.hexagonal.liquidaciones.recibo.domain.model;

import java.math.BigDecimal;

public record ItemReciboView(Integer codigoId, String codigoNombre, BigDecimal importe) {
}
