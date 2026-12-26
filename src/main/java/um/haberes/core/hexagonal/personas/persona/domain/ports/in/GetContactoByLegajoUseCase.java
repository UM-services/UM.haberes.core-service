package um.haberes.core.hexagonal.personas.persona.domain.ports.in;

import java.util.Optional;
import um.haberes.core.hexagonal.personas.persona.domain.model.Contacto;

public interface GetContactoByLegajoUseCase {
    Optional<Contacto> getContactoByLegajo(Long legajoId);
}
