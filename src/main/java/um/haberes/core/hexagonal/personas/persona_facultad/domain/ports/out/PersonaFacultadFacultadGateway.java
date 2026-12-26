package um.haberes.core.hexagonal.personas.persona_facultad.domain.ports.out;

import java.util.Optional;
import um.haberes.core.hexagonal.personas.persona_facultad.domain.model.FacultadResumen;

public interface PersonaFacultadFacultadGateway {
    Optional<FacultadResumen> porId(Integer facultadId);
}
