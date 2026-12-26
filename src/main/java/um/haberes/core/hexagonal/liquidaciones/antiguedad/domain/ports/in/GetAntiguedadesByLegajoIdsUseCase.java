package um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.Antiguedad;

public interface GetAntiguedadesByLegajoIdsUseCase {
    List<Antiguedad> findByLegajoIdsAndPeriodo(List<Long> legajoIds, Integer anho, Integer mes);
}
