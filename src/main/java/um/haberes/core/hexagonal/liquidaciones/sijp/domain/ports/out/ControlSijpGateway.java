package um.haberes.core.hexagonal.liquidaciones.sijp.domain.ports.out;

import java.util.Optional;

import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.ControlSijpView;

public interface ControlSijpGateway {

    Optional<ControlSijpView> porPeriodoSijp(Integer anho, Integer mes);
}
