package um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.out;

import java.math.BigDecimal;
import java.util.Optional;

public interface ControlPeriodoPort {

    Optional<ControlPeriodoSnapshot> find(Integer anho, Integer mes);

    record ControlPeriodoSnapshot(BigDecimal jubilpat, BigDecimal inssjpat, BigDecimal osocipat,
                                  BigDecimal ansalpat, BigDecimal salfapat) {
    }
}
