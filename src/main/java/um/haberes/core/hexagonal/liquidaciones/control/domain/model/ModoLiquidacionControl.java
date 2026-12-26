package um.haberes.core.hexagonal.liquidaciones.control.domain.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class ModoLiquidacionControl {
    private Integer modoLiquidacionId;
    private String descripcion;
    private LocalDateTime created;
    private LocalDateTime updated;
}
