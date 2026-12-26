package um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class AntiguedadLimite {
    @Builder.Default
    private int desde = 0;
    @Builder.Default
    private int hasta = 0;
    @Builder.Default
    private int porcentaje = 0;
}
