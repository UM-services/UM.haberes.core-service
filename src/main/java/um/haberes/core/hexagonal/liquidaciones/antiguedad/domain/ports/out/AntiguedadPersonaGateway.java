package um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.PersonaAntiguedad;

public interface AntiguedadPersonaGateway {
    Optional<PersonaAntiguedad> findByLegajoId(Long legajoId);
    List<PersonaAntiguedad> findByLegajoIds(List<Long> legajoIds);
}
