package um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in;

import um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.Actividad;

public interface CreateActividadUseCase {
    Actividad add(Actividad actividad);
    Actividad add(Long legajoId, Integer anho, Integer mes, Byte docente, Byte otras, Byte clases,
                  Integer dependenciaId);
}
