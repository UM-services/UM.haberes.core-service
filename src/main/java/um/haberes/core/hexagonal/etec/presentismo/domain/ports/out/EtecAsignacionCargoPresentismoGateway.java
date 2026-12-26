package um.haberes.core.hexagonal.etec.presentismo.domain.ports.out;

import java.util.Optional;

import um.haberes.core.hexagonal.etec.presentismo.domain.model.EtecAsignacionCargoPresentismo;

public interface EtecAsignacionCargoPresentismoGateway {

    Optional<EtecAsignacionCargoPresentismo> findById(Long asignacionCargoId);

    boolean estaVigente(Long asignacionCargoId, Long legajoId, Integer anho, Integer mes);
}
