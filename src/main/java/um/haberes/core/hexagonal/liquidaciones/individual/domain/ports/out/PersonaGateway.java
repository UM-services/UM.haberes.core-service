package um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out;

import java.util.Optional;

import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.PersonaView;

public interface PersonaGateway {
    Optional<PersonaView> porLegajo(Long legajoId);
}
