package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.PersonaAcreditacion;

public interface PersonaAcreditacionGateway {
    List<PersonaAcreditacion> porLegajos(List<Long> legajoIds);
}
