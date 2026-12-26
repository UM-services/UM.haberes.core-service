package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model;

import java.math.BigDecimal;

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
public class LegajoBancoView {
    private Long legajoBancoId = null;
    private Long legajoId = null;
    private int anho = 0;
    private int mes = 0;
    private String cbu = "";
    private BigDecimal fijo = BigDecimal.ZERO;
    private BigDecimal porcentaje = BigDecimal.ZERO;
    private Byte resto = 0;
    private BigDecimal acreditado = null;
    private PersonaAcreditacion persona = null;
    private LiquidacionAcreditacion liquidacion = null;
}
