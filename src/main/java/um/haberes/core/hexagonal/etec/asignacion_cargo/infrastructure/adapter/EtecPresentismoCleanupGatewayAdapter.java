package um.haberes.core.hexagonal.etec.asignacion_cargo.infrastructure.adapter;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.etec.asignacion_cargo.domain.ports.out.EtecPresentismoCleanupGateway;
import um.haberes.core.hexagonal.etec.presentismo.domain.ports.in.DeleteEtecPresentismoUseCase;

@Component
@RequiredArgsConstructor
public class EtecPresentismoCleanupGatewayAdapter implements EtecPresentismoCleanupGateway {

    private final DeleteEtecPresentismoUseCase deleteEtecPresentismoUseCase;

    @Override
    public void deleteAllByAsignacionCargoId(Long asignacionCargoId) {
        deleteEtecPresentismoUseCase.deleteAllByAsignacionCargoId(asignacionCargoId);
    }
}
