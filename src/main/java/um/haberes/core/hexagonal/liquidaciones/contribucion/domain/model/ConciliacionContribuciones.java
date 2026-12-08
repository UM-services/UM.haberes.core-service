package um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model;

import java.math.BigDecimal;
import java.util.List;

public record ConciliacionContribuciones(Integer anho, Integer mes, List<ContribucionLegajo> legajos,
                                         BigDecimal totalCalculado, BigDecimal totalF931,
                                         BigDecimal diferencia, BigDecimal tolerancia,
                                         String estado) {

    public ConciliacionContribuciones {
        legajos = legajos == null ? List.of() : List.copyOf(legajos);
    }
}
