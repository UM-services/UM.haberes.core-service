package um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CodigoGrupoCodigo {
    private Integer codigoId;
    @Builder.Default
    private String nombre = "";
    @Builder.Default
    private Byte docente = 0;
    @Builder.Default
    private Byte noDocente = 0;
    @Builder.Default
    private Byte transferible = 0;
    private Long afipConceptoSueldoIdPrimerSemestre;
    private Long afipConceptoSueldoIdSegundoSemestre;
    private AfipConceptoCodigoGrupo afipConceptoSueldoPrimerSemestre;
    private AfipConceptoCodigoGrupo afipConceptoSueldoSegundoSemestre;
    private LocalDateTime created;
    private LocalDateTime updated;
}
