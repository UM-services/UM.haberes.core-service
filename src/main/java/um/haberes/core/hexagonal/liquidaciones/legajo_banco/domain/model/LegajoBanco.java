package um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class LegajoBanco {
    private Long legajoBancoId;
    private Long legajoId;
    @Builder.Default
    private int anho = 0;
    @Builder.Default
    private int mes = 0;
    @Builder.Default
    private String cbu = "";
    @Builder.Default
    private BigDecimal fijo = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal porcentaje = BigDecimal.ZERO;
    @Builder.Default
    private Byte resto = 0;
    private BigDecimal acreditado;
    private PersonaLegajoBanco persona;
    private LiquidacionLegajoBanco liquidacion;
    private LocalDateTime created;
    private LocalDateTime updated;
}
