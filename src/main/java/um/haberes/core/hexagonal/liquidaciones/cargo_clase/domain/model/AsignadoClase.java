package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class AsignadoClase {
    private String uniqueId = null;
    private Long legajoId = null;
    private Integer dependenciaId = null;
    private Long cargoClaseId = null;
    private Long periodoDesde = null;
    private Long periodoHasta = null;
    @Builder.Default
    private BigDecimal basicoDesde = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal basicoHasta = BigDecimal.ZERO;
}
