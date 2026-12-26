package um.haberes.core.hexagonal.personas.persona_facultad.domain.ports.out;

import java.util.Optional;
import um.haberes.core.hexagonal.personas.persona_facultad.domain.model.PersonaResumen;

public interface PersonaFacultadPersonaGateway {
    Optional<PersonaResumen> porLegajo(Long legajoId);
}
