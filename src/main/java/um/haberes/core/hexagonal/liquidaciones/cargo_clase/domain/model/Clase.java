package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Clase {
    private Integer claseId;
    @Builder.Default
    private String nombre = "";
    @Builder.Default
    private BigDecimal valorHora = BigDecimal.ZERO;
    private LocalDateTime created;
    private LocalDateTime updated;
}
