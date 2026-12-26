package um.haberes.core.hexagonal.liquidaciones.novedad.domain.model;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class NovedadAcumulado {
    private String unified = null;
    private Long legajoId = null;
    private Integer anho = null;
    private Integer mes = null;
    private Integer codigoId = null;
    private BigDecimal importe = null;
    private Integer cantidad = null;
}
