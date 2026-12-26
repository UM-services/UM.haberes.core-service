package um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.ActividadPeriodo;

public interface GetActividadPeriodoByLegajoUseCase {
    List<ActividadPeriodo> findAllByPeriodo(Long legajoId, Integer anho, Integer mes);
}
