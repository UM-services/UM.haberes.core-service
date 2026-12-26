package um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.out;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadExiste;

public interface NovedadExisteRepository {
    List<NovedadExiste> findAllByPeriodo(Integer anho, Integer mes);
}
