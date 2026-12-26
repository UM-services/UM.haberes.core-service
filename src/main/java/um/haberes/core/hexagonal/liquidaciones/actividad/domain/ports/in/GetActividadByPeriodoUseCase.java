package um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.ActividadPeriodoView;

public interface GetActividadByPeriodoUseCase {

    List<ActividadPeriodoView> porPeriodo(Integer anho, Integer mes);
}
