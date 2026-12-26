package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model;

import java.math.BigDecimal;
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
public class EtecAsignacionGeneracion {
    private Long legajoId;
    private Integer categoriaId;
    private Integer dependenciaId;
    private BigDecimal horasCargo;
}
