package um.haberes.core.hexagonal.liquidaciones.novedad.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class NovedadExiste {
    private String uniqueId;
    private Long legajoId;
    private Integer anho;
    private Integer mes;
}
