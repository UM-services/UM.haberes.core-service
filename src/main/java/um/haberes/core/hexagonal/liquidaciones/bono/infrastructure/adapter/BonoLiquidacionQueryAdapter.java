package um.haberes.core.hexagonal.liquidaciones.bono.infrastructure.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.ports.out.LiquidacionQueryPort;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionByUniqueKeyUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByDependenciaUseCase;

@Component
@RequiredArgsConstructor
public class BonoLiquidacionQueryAdapter implements LiquidacionQueryPort {
    private final GetLiquidacionByUniqueKeyUseCase uniqueKeyUseCase;
    private final GetLiquidacionesByDependenciaUseCase dependenciaUseCase;

    @Override
    public boolean existsByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes) {
        return uniqueKeyUseCase.getLiquidacionByUniqueKey(legajoId, anho, mes).isPresent();
    }

    @Override
    public List<Long> findLegajoIdsByDependencia(Integer dependenciaId, Integer anho, Integer mes, String salida) {
        return dependenciaUseCase.getLiquidacionesByDependencia(dependenciaId, anho, mes, salida).stream()
                .map(liquidacion -> liquidacion.getLegajoId()).distinct().toList();
    }
}
