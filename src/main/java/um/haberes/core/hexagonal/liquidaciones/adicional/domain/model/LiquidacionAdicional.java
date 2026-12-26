package um.haberes.core.hexagonal.liquidaciones.adicional.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class LiquidacionAdicional {
    private Long liquidacionAdicionalId;
    private Long legajoId;
    private Integer anho;
    private Integer mes;
    private Integer dependenciaId;
    @Builder.Default
    private BigDecimal adicional = BigDecimal.ZERO;
    private PersonaLiquidacionAdicional persona;
    private DependenciaLiquidacionAdicional dependencia;
    private LocalDateTime created;
    private LocalDateTime updated;
}
