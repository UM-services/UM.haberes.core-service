package um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.domain.model.ModoLiquidacion;

public interface ModoLiquidacionRepository {
    List<ModoLiquidacion> findAll();
    Optional<ModoLiquidacion> findByModoLiquidacionId(Integer modoLiquidacionId);
}
