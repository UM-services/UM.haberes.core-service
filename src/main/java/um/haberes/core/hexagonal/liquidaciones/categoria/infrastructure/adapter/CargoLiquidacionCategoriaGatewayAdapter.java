package um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargoLiquidacionesByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.CargoLiquidacionView;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.out.CargoLiquidacionCategoriaGateway;

@Component
@RequiredArgsConstructor
public class CargoLiquidacionCategoriaGatewayAdapter implements CargoLiquidacionCategoriaGateway {

    private final GetCargoLiquidacionesByLegajoUseCase cargoLiquidacionUseCase;

    @Override
    public List<CargoLiquidacionView> porLegajo(Long legajoId, Integer anho, Integer mes) {
        return cargoLiquidacionUseCase.getCargosByLegajo(legajoId, anho, mes).stream()
                .map(cargo -> new CargoLiquidacionView(cargo.getCargoLiquidacionId(), cargo.getLegajoId(),
                        cargo.getDependenciaId(), null, null, null, cargo.getCategoriaId(), null, null,
                        null, null, 0, 0, null, false))
                .toList();
    }
}
