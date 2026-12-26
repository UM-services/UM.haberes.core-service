package um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.Actividad;

public interface ActividadRepository {
    List<Actividad> findAllByLegajoId(Long legajoId);
    Optional<Actividad> findByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
    List<Actividad> findAllByAnhoAndMes(Integer anho, Integer mes);
    Optional<Actividad> findById(Long actividadId);
    Actividad save(Actividad actividad);
}
