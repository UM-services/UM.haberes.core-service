package um.haberes.core.hexagonal.etec.control_etec.infrastructure.adapter;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.etec.control_etec.domain.ports.out.ControlEtecEscalaHoraGateway;
import um.haberes.core.hexagonal.etec.hora_escala.domain.ports.in.CopiarEscalaHoraEtecUseCase;

@Component
@RequiredArgsConstructor
public class ControlEtecEscalaHoraGatewayAdapter implements ControlEtecEscalaHoraGateway {

    private final CopiarEscalaHoraEtecUseCase copiarEscalaHoraEtecUseCase;

    @Override
    public void copiarEscalaHora(Long controlOrigenId, Long controlDestinoId) {
        copiarEscalaHoraEtecUseCase.copiar(controlOrigenId, controlDestinoId);
    }
}
