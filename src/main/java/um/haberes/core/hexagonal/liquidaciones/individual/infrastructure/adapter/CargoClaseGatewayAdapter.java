package um.haberes.core.hexagonal.liquidaciones.individual.infrastructure.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in.GetCargosConClaseUseCase;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.CargoConClaseView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.CargoClaseGateway;

@Component
@RequiredArgsConstructor
public class CargoClaseGatewayAdapter implements CargoClaseGateway {

    private final GetCargosConClaseUseCase getCargosConClaseUseCase;

    @Override
    public List<CargoConClaseView> porLegajo(Long legajoId, Integer anho, Integer mes) {
        return getCargosConClaseUseCase.porLegajo(legajoId, anho, mes).stream()
                .map(cargo -> new CargoConClaseView(cargo.cargoClaseDetalleId(), cargo.anho(), cargo.mes(),
                        cargo.descripcion(), cargo.facultadReducido(), cargo.sedeNombre(), cargo.periodoDesde(),
                        cargo.periodoHasta(), cargo.horas(), cargo.valorHora()))
                .toList();
    }

    @Override
    public boolean tieneCargos(Long legajoId, Integer anho, Integer mes) {
        return getCargosConClaseUseCase.tieneCargos(legajoId, anho, mes);
    }
}
