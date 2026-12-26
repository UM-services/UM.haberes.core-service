package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.usecases;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargoLiquidacionesByLegajoIdsAndPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.CargoLiquidacionRepository;

@Component
@RequiredArgsConstructor
public class GetCargoLiquidacionesByLegajoIdsAndPeriodoUseCaseImpl implements GetCargoLiquidacionesByLegajoIdsAndPeriodoUseCase {
    private final CargoLiquidacionRepository repository;
    @Override
    public List<CargoLiquidacion> getCargoLiquidacionesByLegajoIdsAndPeriodo(List<Long> legajoIds, Integer anho, Integer mes) {
        if (legajoIds == null || legajoIds.isEmpty()) return List.of();
        return repository.findAllByLegajoIdInAndAnhoAndMes(legajoIds, anho, mes);
    }
}
