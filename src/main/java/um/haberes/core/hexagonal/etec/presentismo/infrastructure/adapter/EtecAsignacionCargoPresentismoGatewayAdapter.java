package um.haberes.core.hexagonal.etec.presentismo.infrastructure.adapter;

import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.etec.asignacion_cargo.domain.ports.in.GetEtecAsignacionCargoUseCase;
import um.haberes.core.hexagonal.etec.presentismo.domain.model.EtecAsignacionCargoPresentismo;
import um.haberes.core.hexagonal.etec.presentismo.domain.ports.out.EtecAsignacionCargoPresentismoGateway;

@Component
@RequiredArgsConstructor
public class EtecAsignacionCargoPresentismoGatewayAdapter
        implements EtecAsignacionCargoPresentismoGateway {

    private final GetEtecAsignacionCargoUseCase getEtecAsignacionCargoUseCase;

    @Override
    public Optional<EtecAsignacionCargoPresentismo> findById(Long asignacionCargoId) {
        if (asignacionCargoId == null) {
            return Optional.empty();
        }
        return getEtecAsignacionCargoUseCase.getById(asignacionCargoId)
                .map(asignacion -> EtecAsignacionCargoPresentismo.builder()
                        .asignacionCargoId(asignacion.getAsignacionCargoId())
                        .legajoId(asignacion.getLegajoId())
                        .categoriaId(asignacion.getCategoriaId())
                        .dependenciaId(asignacion.getDependenciaId())
                        .build());
    }

    @Override
    public boolean estaVigente(Long asignacionCargoId, Long legajoId, Integer anho, Integer mes) {
        if (asignacionCargoId == null || legajoId == null) {
            return false;
        }
        return getEtecAsignacionCargoUseCase.getVigentesByLegajoAndPeriodo(legajoId, anho, mes)
                .stream()
                .anyMatch(item -> asignacionCargoId.equals(item.getAsignacionCargoId()));
    }
}
