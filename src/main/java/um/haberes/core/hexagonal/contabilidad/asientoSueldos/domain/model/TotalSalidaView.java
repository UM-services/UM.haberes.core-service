package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.math.BigDecimal;

public record TotalSalidaView(BigDecimal totalRemunerativo, BigDecimal totalNoRemunerativo, BigDecimal totalNeto) {
}
