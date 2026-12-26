package um.haberes.core.hexagonal.liquidaciones.categoria.domain.model;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class AsignadoCategoria {
    private String uniqueId = null;
    private Long legajoId = null;
    private Integer dependenciaId = null;
    private Integer categoriaId = null;
    private Long periodoDesde = null;
    private Long periodoHasta = null;
    @Builder.Default
    private BigDecimal basicoDesde = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal basicoHasta = BigDecimal.ZERO;
}
