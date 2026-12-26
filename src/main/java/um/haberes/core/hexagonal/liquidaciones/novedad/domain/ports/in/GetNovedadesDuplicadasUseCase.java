package um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadDuplicada;

public interface GetNovedadesDuplicadasUseCase {
    List<NovedadDuplicada> findAllByPeriodo(Integer anho, Integer mes);
}
