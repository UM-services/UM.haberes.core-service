package um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CodigoResponse {

    private Integer codigoId;

    private String nombre;

    private Byte docente;

    private Byte noDocente;

    private Byte transferible;

    private Long afipConceptoSueldoIdPrimerSemestre;

    private Long afipConceptoSueldoIdSegundoSemestre;

    private AfipConceptoSueldoResponse afipConceptoSueldoPrimerSemestre;

    private AfipConceptoSueldoResponse afipConceptoSueldoSegundoSemestre;
}
