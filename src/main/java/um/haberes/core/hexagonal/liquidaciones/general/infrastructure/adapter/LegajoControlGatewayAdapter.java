package um.haberes.core.hexagonal.liquidaciones.general.infrastructure.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.general.domain.model.LegajoControlView;
import um.haberes.core.hexagonal.liquidaciones.general.domain.ports.out.LegajoControlGateway;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.ports.in.LegajoControlUseCase;

@Component
@RequiredArgsConstructor
public class LegajoControlGatewayAdapter implements LegajoControlGateway {

    private final LegajoControlUseCase legajoControlUseCase;

    @Override
    public List<LegajoControlView> porPeriodo(Integer anho, Integer mes) {
        return legajoControlUseCase.porPeriodo(anho, mes).stream()
                .map(control -> new LegajoControlView(control.legajoControlId(), control.legajoId(),
                        control.anho(), control.mes(), control.liquidado(), control.fusionado(),
                        control.bonoEnviado()))
                .toList();
    }

    @Override
    public void desmarcarPeriodo(Integer anho, Integer mes) {
        legajoControlUseCase.desmarcarPeriodo(anho, mes);
    }
}
