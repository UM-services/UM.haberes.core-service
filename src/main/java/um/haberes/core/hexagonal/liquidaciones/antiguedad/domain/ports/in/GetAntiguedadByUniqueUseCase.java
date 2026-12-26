package um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in;

import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.Antiguedad;

public interface GetAntiguedadByUniqueUseCase {
    Antiguedad findByUnique(Long legajoId, Integer anho, Integer mes);
    Optional<Antiguedad> findOptional(Long legajoId, Integer anho, Integer mes);
}
