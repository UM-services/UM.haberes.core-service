package um.haberes.core.hexagonal.seguridad.domain.ports.out;

import java.util.Optional;

import um.haberes.core.hexagonal.seguridad.domain.model.PersonaAuthView;

public interface PersonaAuthGateway {
    Optional<PersonaAuthView> porLegajo(Long legajoId);
}
