package um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.LiquidacionAdicional;

public interface LiquidacionAdicionalRepository {
    List<LiquidacionAdicional> findAllByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
    List<LiquidacionAdicional> findAllByLegajoIdInAndAnhoAndMes(List<Long> legajoIds, Integer anho, Integer mes);
    List<LiquidacionAdicional> findAllByAnhoAndMes(Integer anho, Integer mes);
    Optional<LiquidacionAdicional> findByLegajoIdAndAnhoAndMesAndDependenciaId(Long legajoId, Integer anho, Integer mes, Integer dependenciaId);
    void deleteAllByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
    LiquidacionAdicional save(LiquidacionAdicional liquidacionAdicional);
}
