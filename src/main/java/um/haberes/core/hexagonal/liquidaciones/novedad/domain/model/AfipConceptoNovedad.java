package um.haberes.core.hexagonal.liquidaciones.novedad.domain.model;
import lombok.AllArgsConstructor; import lombok.Builder; import lombok.Getter; import lombok.NoArgsConstructor; import lombok.Setter;
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class AfipConceptoNovedad {
    private Long afipConceptoSueldoId; private String descripcion; private Byte asignado;
}
