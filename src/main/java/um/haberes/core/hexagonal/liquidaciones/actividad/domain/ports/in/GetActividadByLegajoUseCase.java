package um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.Actividad;

public interface GetActividadByLegajoUseCase {
    List<Actividad> findAllByLegajoId(Long legajoId);
}
