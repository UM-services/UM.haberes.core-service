package um.haberes.core.hexagonal.personas.persona.domain.ports.out;

import java.util.Optional;
import um.haberes.core.hexagonal.personas.persona.domain.model.DependenciaPersona;

public interface DependenciaPersonaGateway {
    Optional<DependenciaPersona> porId(Integer dependenciaId);
}
