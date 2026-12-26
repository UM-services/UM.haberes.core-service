package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EscalaHoraGeneracion {
    private Long escalaHoraEtecId;
    private Long controlEtecId;
    private Integer categoriaId;
    private BigDecimal horasDesde;
    private BigDecimal horasHasta;
    private BigDecimal montoFijo;
    private BigDecimal valorHora;

    public boolean contiene(BigDecimal horas) {
        return horas != null && horasDesde != null && horasHasta != null
                && horas.compareTo(horasDesde) >= 0 && horas.compareTo(horasHasta) <= 0;
    }

    public BigDecimal importe(BigDecimal horas) {
        return montoFijo.add(horas.multiply(valorHora)).setScale(2, RoundingMode.HALF_UP);
    }
}
