package um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in;

import java.math.BigDecimal;
import java.util.List;

public interface GetIndiceAntiguedadUseCase {
    List<BigDecimal> indiceAntiguedad(Long legajoId, Integer anho, Integer mes);
}
