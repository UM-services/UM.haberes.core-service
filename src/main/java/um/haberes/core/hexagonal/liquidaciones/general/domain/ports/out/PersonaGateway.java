package um.haberes.core.hexagonal.liquidaciones.general.domain.ports.out;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.general.domain.model.PersonaView;

public interface PersonaGateway {
    List<PersonaView> liquidables();
}
