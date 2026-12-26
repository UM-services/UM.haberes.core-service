package um.haberes.core.hexagonal.liquidaciones.item_detalle.infrastructure.adapter;

import java.util.Optional;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.control.domain.ports.in.GetControlByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.ports.out.ControlItemDetalleGateway;

@Component
@RequiredArgsConstructor
public class ControlItemDetalleGatewayAdapter implements ControlItemDetalleGateway {
    private final GetControlByPeriodoUseCase getControlByPeriodoUseCase;

    @Override
    public Optional<ControlPorcentajes> porcentajesPorPeriodo(Integer anho, Integer mes) {
        return getControlByPeriodoUseCase.findByPeriodoOpcional(anho, mes)
                .map(control -> new ControlPorcentajes(control.getJubilaem(), control.getInssjpem(),
                        control.getOsociaem()));
    }
}
