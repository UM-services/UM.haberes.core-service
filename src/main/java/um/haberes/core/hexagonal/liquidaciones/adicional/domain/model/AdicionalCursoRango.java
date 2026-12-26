package um.haberes.core.hexagonal.liquidaciones.adicional.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class AdicionalCursoRango {
    private Long adicionalCursoRangoId;
    @Builder.Default
    private int horasDesde = 0;
    @Builder.Default
    private int horasHasta = 0;
    @Builder.Default
    private BigDecimal porcentaje = BigDecimal.ZERO;
    private Long adicionalCursoTablaId;
    private LocalDateTime created;
    private LocalDateTime updated;
}
