package um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class AfipConceptoCodigoGrupo {
    private Long afipConceptoSueldoId;
    @Builder.Default
    private String descripcion = "";
    @Builder.Default
    private Byte asignado = 0;
    private LocalDateTime created;
    private LocalDateTime updated;
}
