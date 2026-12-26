package um.haberes.core.hexagonal.liquidaciones.item_detalle.infrastructure.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargoLiquidacionesByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.model.CargoDetalleBasicoView;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.ports.out.CargoDetalleGateway;

@Component
@RequiredArgsConstructor
public class CargoDetalleGatewayAdapter implements CargoDetalleGateway {

    private final GetCargoLiquidacionesByLegajoUseCase getCargoLiquidacionesByLegajoUseCase;

    @Override
    public List<CargoDetalleBasicoView> porLegajo(Long legajoId, Integer anho, Integer mes) {
        return getCargoLiquidacionesByLegajoUseCase.getCargosByLegajo(legajoId, anho, mes).stream()
                .map(cargo -> new CargoDetalleBasicoView(cargo.getCategoriaBasico()))
                .toList();
    }
}
