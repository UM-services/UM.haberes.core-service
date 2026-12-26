package um.haberes.core.hexagonal.liquidaciones.situacion.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.situacion.domain.model.Situacion;

public interface SituacionRepository {
    List<Situacion> findAll();
    Optional<Situacion> findById(Integer situacionId);
}
