package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model;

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
public class CursoFusionGeneracion {
    private Integer facultadId;
    private Integer geograficaId;
    private CategoriaLiquidacion categoria;
}
