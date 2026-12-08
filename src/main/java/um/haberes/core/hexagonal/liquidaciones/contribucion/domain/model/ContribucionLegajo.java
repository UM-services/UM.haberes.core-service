package um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model;

import java.math.BigDecimal;
import java.util.List;

public record ContribucionLegajo(Long legajoId, String cuil, String apellidoNombre,
                                 BigDecimal base1, BigDecimal base5, BigDecimal base8,
                                 BigDecimal base9, List<ContribucionLinea> lineas,
                                 BigDecimal total) {

    public ContribucionLegajo {
        lineas = lineas == null ? List.of() : List.copyOf(lineas);
    }
}
