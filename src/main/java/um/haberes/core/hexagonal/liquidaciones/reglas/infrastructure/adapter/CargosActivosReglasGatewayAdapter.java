package um.haberes.core.hexagonal.liquidaciones.reglas.infrastructure.adapter;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargosActivosByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out.CargosActivosReglasGateway;

@Component
@RequiredArgsConstructor
public class CargosActivosReglasGatewayAdapter implements CargosActivosReglasGateway {

    private final GetCargosActivosByLegajoUseCase getCargosActivosByLegajoUseCase;

    @Override
    public boolean tieneCargosActivos(Long legajoId, Integer anho, Integer mes) {
        return !getCargosActivosByLegajoUseCase.getCargosActivosByLegajo(legajoId, anho, mes).isEmpty();
    }
}
