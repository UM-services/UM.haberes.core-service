package um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.TotalNovedad;

public interface TotalNovedadRepository {
    List<TotalNovedad> findAllByAnhoAndMes(Integer anho, Integer mes);
    Optional<TotalNovedad> findByAnhoAndMesAndCodigoId(Integer anho, Integer mes, Integer codigoId);
}
