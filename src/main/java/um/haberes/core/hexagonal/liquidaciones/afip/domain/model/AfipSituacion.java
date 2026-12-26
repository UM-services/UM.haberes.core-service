package um.haberes.core.hexagonal.liquidaciones.afip.domain.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class AfipSituacion {
    @Builder.Default
    private int afipSituacionId = 0;
    @Builder.Default
    private String descripcion = "";
    private LocalDateTime created;
    private LocalDateTime updated;
}
