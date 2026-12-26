package um.haberes.core.hexagonal.liquidaciones.reglas.infrastructure.adapter;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in.GetCargosConClaseUseCase;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out.CargosClaseReglasGateway;

@Component
@RequiredArgsConstructor
public class CargosClaseReglasGatewayAdapter implements CargosClaseReglasGateway {

    private final GetCargosConClaseUseCase getCargosConClaseUseCase;

    @Override
    public boolean tieneCargosConClase(Long legajoId, Integer anho, Integer mes) {
        return getCargosConClaseUseCase.tieneCargos(legajoId, anho, mes);
    }
}
