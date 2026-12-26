package um.haberes.core.hexagonal.liquidaciones.designacion.domain.ports.in;

import java.math.BigDecimal;
import java.util.List;

public interface DesignacionToolUseCase {
    void depurarFusionByLegajo(Long legajoId, Integer anho, Integer mes);
    List<BigDecimal> indiceAntiguedad(Long legajoId, Integer anho, Integer mes);
}
