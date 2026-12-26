package um.haberes.core.hexagonal.etec.hora_escala.infrastructure.adapter;

import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.etec.control_etec.domain.ports.in.GetControlEtecUseCase;
import um.haberes.core.hexagonal.etec.hora_escala.domain.ports.out.EtecControlEscalaGateway;

@Component
@RequiredArgsConstructor
public class EtecControlEscalaGatewayAdapter implements EtecControlEscalaGateway {

    private final GetControlEtecUseCase getControlEtecUseCase;

    @Override
    public Optional<Long> controlEtecIdPorPeriodo(Integer anho, Integer mes) {
        return getControlEtecUseCase.findByPeriodo(anho, mes)
                .map(control -> control.getControlEtecId());
    }
}
