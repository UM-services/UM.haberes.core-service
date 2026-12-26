package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.adapter;

import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargoLiquidacionesByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.CargoLiquidacionReciboGateway;

@Component
@RequiredArgsConstructor
public class CargoLiquidacionReciboGatewayAdapter implements CargoLiquidacionReciboGateway {

    private final GetCargoLiquidacionesByLegajoUseCase getCargoLiquidacionesByLegajoUseCase;

    @Override
    public Optional<String> primeraCategoriaNombre(Long legajoId, Integer anho, Integer mes) {
        return getCargoLiquidacionesByLegajoUseCase.getCargosByLegajo(legajoId, anho, mes).stream()
                .map(cargo -> cargo.getCategoriaNombre())
                .filter(valor -> valor != null && !valor.isBlank())
                .findFirst();
    }
}
