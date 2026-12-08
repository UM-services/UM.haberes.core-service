package um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.out;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ControlContribucion;

public interface ControlContribucionRepository {

    List<ControlContribucion> findAllByPeriodo(Integer anho, Integer mes);

    List<ControlContribucion> replace(Integer anho, Integer mes, List<ControlContribucion> filas);

    void deleteByPeriodo(Integer anho, Integer mes);
}
