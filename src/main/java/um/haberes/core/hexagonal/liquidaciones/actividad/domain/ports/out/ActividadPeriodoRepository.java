package um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.out;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.ActividadPeriodo;

public interface ActividadPeriodoRepository {
    List<ActividadPeriodo> findAllByLegajoIdAndPeriodoGreaterThanEqual(Long legajoId, Long periodo);
}
