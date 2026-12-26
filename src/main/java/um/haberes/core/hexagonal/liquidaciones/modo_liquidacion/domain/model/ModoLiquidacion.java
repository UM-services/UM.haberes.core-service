package um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.domain.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class ModoLiquidacion {
    private Integer modoLiquidacionId;
    @Builder.Default
    private String descripcion = "";
    private LocalDateTime created;
    private LocalDateTime updated;
}
