package um.haberes.core.hexagonal.liquidaciones.bono.infrastructure.adapter;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.ports.out.CargoClaseDetalleQueryPort;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in.CargoClaseDetalleUseCase;

@Component
@RequiredArgsConstructor
public class BonoCargoClaseDetalleQueryAdapter implements CargoClaseDetalleQueryPort {
    private final CargoClaseDetalleUseCase cargoClaseDetalleUseCase;

    @Override
    public boolean existsByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes) {
        return cargoClaseDetalleUseCase.existsByLegajoIdAndAnhoAndMes(legajoId, anho, mes);
    }
}
