package um.haberes.core.hexagonal.liquidaciones.afip.domain.model;

import java.math.BigDecimal;

public record ItemLiquidacionView(Long legajoId, Integer anho, Integer mes, Integer codigoId,
                                  String codigoNombre, BigDecimal importe,
                                  PersonaFiscalItemView persona) {
}
