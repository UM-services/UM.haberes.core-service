package um.haberes.core.hexagonal.liquidaciones.recibo.domain.model;

import java.math.BigDecimal;
import java.util.List;

public record ContribucionLegajoRecibo(BigDecimal total, List<ContribucionLineaRecibo> lineas) {

    public ContribucionLegajoRecibo {
        lineas = lineas == null ? List.of() : List.copyOf(lineas);
    }
}
