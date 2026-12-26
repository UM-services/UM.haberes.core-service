package um.haberes.core.hexagonal.liquidaciones.control.domain.ports.in;

import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.control.domain.model.Control;

public interface GetControlByPeriodoUseCase {
    Control findByPeriodo(Integer anho, Integer mes);
    Optional<Control> findByPeriodoOpcional(Integer anho, Integer mes);
}
