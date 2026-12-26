package um.haberes.core.hexagonal.liquidaciones.designacion.domain.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Designacion {
    private Integer categoriaId;
    private Integer designacionTipoId;
    private Integer cargoTipoId;
    @Builder.Default
    private Byte anual = 0;
    @Builder.Default
    private Byte semestral = 0;
    @Builder.Default
    private Byte aCargo = 0;
    private LocalDateTime created;
    private LocalDateTime updated;
}
