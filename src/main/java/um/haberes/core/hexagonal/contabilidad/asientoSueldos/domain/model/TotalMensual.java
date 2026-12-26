package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class TotalMensual {
    private String uniqueId = null;
    private Integer anho = null;
    private Integer mes = null;
    private Integer codigoId = null;
    @Builder.Default
    private BigDecimal total = BigDecimal.ZERO;
}
