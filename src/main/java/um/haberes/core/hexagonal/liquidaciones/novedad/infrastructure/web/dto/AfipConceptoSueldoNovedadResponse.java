package um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.web.dto;
import lombok.AllArgsConstructor; import lombok.Builder; import lombok.Getter; import lombok.NoArgsConstructor; import lombok.Setter;
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class AfipConceptoSueldoNovedadResponse {
    private Long afipConceptoSueldoId; private String descripcion; private Byte asignado;
}
