package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CargoLiquidacionNoDocente {
    private String uniqueId = null;
    private Long legajoId = null;
    private Integer anho = null;
    private Integer mes = null;
}
