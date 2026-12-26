package um.haberes.core.hexagonal.liquidaciones.reglas.infrastructure.adapter;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.control.domain.ports.in.GetControlPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out.ControlPeriodoReglasGateway;

@Component
@RequiredArgsConstructor
public class ControlPeriodoReglasGatewayAdapter implements ControlPeriodoReglasGateway {

    private final GetControlPeriodoUseCase getControlPeriodoUseCase;

    @Override
    public boolean existePeriodo(Integer anho, Integer mes) {
        return getControlPeriodoUseCase.porPeriodo(anho, mes).isPresent();
    }
}
