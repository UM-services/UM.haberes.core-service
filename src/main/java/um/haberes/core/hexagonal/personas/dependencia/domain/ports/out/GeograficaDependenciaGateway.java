package um.haberes.core.hexagonal.personas.dependencia.domain.ports.out;

import java.util.Optional;
import um.haberes.core.hexagonal.personas.dependencia.domain.model.GeograficaResumen;

public interface GeograficaDependenciaGateway {
    Optional<GeograficaResumen> porId(Integer geograficaId);
}
