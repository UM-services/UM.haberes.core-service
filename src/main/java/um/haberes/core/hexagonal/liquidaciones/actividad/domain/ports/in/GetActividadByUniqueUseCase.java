package um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in;

import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.Actividad;

public interface GetActividadByUniqueUseCase {
    Actividad findByUnique(Long legajoId, Integer anho, Integer mes);
    Optional<Actividad> findOptional(Long legajoId, Integer anho, Integer mes);
}
