package um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadFiscalView;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.NovedadView;

public interface GetNovedadViewsUseCase {
    List<NovedadView> porLegajo(Long legajoId, Integer anho, Integer mes);

    Set<Long> legajosConNovedades(Integer anho, Integer mes);

    Optional<NovedadView> porClaveSinDependencia(Long legajoId, Integer anho, Integer mes, Integer codigoId);

    List<NovedadFiscalView> porCodigo(Integer codigoId, Integer anho, Integer mes);
}
