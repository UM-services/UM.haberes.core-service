package um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class LegajoControl {
    private Long legajoControlId;
    private Long legajoId;
    @Builder.Default
    private int anho = 0;
    @Builder.Default
    private int mes = 0;
    @Builder.Default
    private Byte liquidado = 0;
    @Builder.Default
    private Byte fusionado = 0;
    @Builder.Default
    private Byte bonoEnviado = 0;
    private PersonaLegajoControl persona;
    private LocalDateTime created;
    private LocalDateTime updated;
}
