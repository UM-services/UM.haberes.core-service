package um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.out;

import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.AntiguedadPeriodo;

public interface AntiguedadPeriodoRepository {
    Optional<AntiguedadPeriodo> findTopByLegajoIdAndPeriodoLessThanOrderByPeriodoDesc(Long legajoId, Long periodo);
    Optional<AntiguedadPeriodo> findTopByLegajoIdAndPeriodoLessThanEqualOrderByPeriodoDesc(Long legajoId, Long periodo);
}
