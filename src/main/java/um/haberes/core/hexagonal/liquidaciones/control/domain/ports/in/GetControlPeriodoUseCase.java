package um.haberes.core.hexagonal.liquidaciones.control.domain.ports.in;

import java.util.Optional;

import um.haberes.core.hexagonal.liquidaciones.control.domain.model.ControlSijpView;
import um.haberes.core.hexagonal.liquidaciones.control.domain.model.ControlView;

public interface GetControlPeriodoUseCase {

    Optional<ControlView> porPeriodo(Integer anho, Integer mes);

    Optional<ControlSijpView> porPeriodoSijp(Integer anho, Integer mes);
}
