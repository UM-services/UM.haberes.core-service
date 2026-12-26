package um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadAcumulado;

public interface GetNovedadesAcumuladasUseCase {
    List<NovedadAcumulado> findAllByCodigo(Integer codigoId, Integer anho, Integer mes);
}
