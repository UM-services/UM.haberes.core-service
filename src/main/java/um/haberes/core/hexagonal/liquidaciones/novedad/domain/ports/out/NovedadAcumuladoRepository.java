package um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadAcumulado;

public interface NovedadAcumuladoRepository {
    List<NovedadAcumulado> findAllByCodigoIdAndAnhoAndMes(Integer codigoId, Integer anho, Integer mes);
}
