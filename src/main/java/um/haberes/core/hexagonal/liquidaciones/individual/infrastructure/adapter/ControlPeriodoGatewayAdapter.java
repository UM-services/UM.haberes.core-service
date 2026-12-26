package um.haberes.core.hexagonal.liquidaciones.individual.infrastructure.adapter;

import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.control.domain.ports.in.GetControlPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.ControlView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.ControlPeriodoGateway;

@Component
@RequiredArgsConstructor
public class ControlPeriodoGatewayAdapter implements ControlPeriodoGateway {

    private final GetControlPeriodoUseCase getControlPeriodoUseCase;

    @Override
    public Optional<ControlView> porPeriodo(Integer anho, Integer mes) {
        return getControlPeriodoUseCase.porPeriodo(anho, mes)
                .map(control -> new ControlView(control.controlId(), control.anho(), control.mes(),
                        control.modoLiquidacionId()));
    }
}
