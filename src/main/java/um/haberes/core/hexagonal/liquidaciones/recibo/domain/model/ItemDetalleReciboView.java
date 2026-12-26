package um.haberes.core.hexagonal.liquidaciones.recibo.domain.model;

import java.math.BigDecimal;

public record ItemDetalleReciboView(Integer codigoId, BigDecimal cantidad, String unidad,
                                    BigDecimal baseCalculo, BigDecimal porcentaje) {
}
