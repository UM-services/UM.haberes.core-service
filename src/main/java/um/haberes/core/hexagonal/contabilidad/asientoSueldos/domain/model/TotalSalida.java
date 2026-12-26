package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class TotalSalida {
    private String uniqueId = null;
    private Integer anho = null;
    private Integer mes = null;
    @Builder.Default
    private BigDecimal totalRemunerativo = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal totalNoRemunerativo = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal totalDeduccion = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal totalNeto = BigDecimal.ZERO;
}
