package um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out;

import java.util.Optional;

import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.ControlView;

public interface ControlPeriodoGateway {

    Optional<ControlView> porPeriodo(Integer anho, Integer mes);
}
