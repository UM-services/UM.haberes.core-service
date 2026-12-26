package um.haberes.core.hexagonal.personas.persona.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.personas.persona.domain.model.Contacto;

public interface GetContactosByLegajoIdsUseCase {
    List<Contacto> getContactosByLegajoIds(List<Long> legajoIds);
}
