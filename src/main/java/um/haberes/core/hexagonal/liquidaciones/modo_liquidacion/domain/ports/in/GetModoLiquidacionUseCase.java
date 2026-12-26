package um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.domain.ports.in;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.domain.model.ModoLiquidacion;

public interface GetModoLiquidacionUseCase {
    List<ModoLiquidacion> findAll();
    ModoLiquidacion findByModoLiquidacionId(Integer modoLiquidacionId);
    Optional<ModoLiquidacion> findOptionalById(Integer modoLiquidacionId);
}
