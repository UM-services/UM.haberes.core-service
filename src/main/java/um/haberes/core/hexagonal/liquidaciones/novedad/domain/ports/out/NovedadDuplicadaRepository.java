package um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.out;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadDuplicada;

public interface NovedadDuplicadaRepository {
    List<NovedadDuplicada> findAllByPeriodo(Integer anho, Integer mes);
}
