package um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in;

import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.Actividad;

public interface UpdateActividadUseCase {
    Actividad update(Actividad actividad, Long actividadId);
    Optional<Actividad> updateValues(Long actividadId, Byte docente, Byte otras, Byte clases, Integer dependenciaId);
}
