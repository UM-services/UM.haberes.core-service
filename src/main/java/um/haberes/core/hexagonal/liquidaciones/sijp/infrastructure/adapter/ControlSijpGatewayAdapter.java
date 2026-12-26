package um.haberes.core.hexagonal.liquidaciones.sijp.infrastructure.adapter;

import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.control.domain.ports.in.GetControlPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.ControlSijpView;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.ports.out.ControlSijpGateway;

@Component
@RequiredArgsConstructor
public class ControlSijpGatewayAdapter implements ControlSijpGateway {

    private final GetControlPeriodoUseCase getControlPeriodoUseCase;

    @Override
    public Optional<ControlSijpView> porPeriodoSijp(Integer anho, Integer mes) {
        return getControlPeriodoUseCase.porPeriodoSijp(anho, mes)
                .map(control -> new ControlSijpView(control.fechaHasta(), control.maximo1sijp(),
                        control.maximo4sijp(), control.maximo5sijp(), control.minimoAporte()));
    }
}
