package um.haberes.core.hexagonal.liquidaciones.designacion.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.designacion.domain.model.DocenteDesignacion;

public interface DocenteDesignacionRepository {
    List<DocenteDesignacion> findAllByAnhoAndMes(Integer anho, Integer mes);
    List<DocenteDesignacion> findAllByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
}
