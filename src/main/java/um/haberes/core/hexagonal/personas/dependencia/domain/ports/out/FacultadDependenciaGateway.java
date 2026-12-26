package um.haberes.core.hexagonal.personas.dependencia.domain.ports.out;

import java.util.Optional;
import um.haberes.core.hexagonal.personas.dependencia.domain.model.FacultadResumen;

public interface FacultadDependenciaGateway {
    Optional<FacultadResumen> porId(Integer facultadId);
}
