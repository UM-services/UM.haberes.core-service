package um.haberes.core.hexagonal.liquidaciones.control.domain.ports.out;

import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.control.domain.model.Control;

public interface ControlRepository {
    Optional<Control> findByAnhoAndMes(Integer anho, Integer mes);
    Optional<Control> findByControlId(Long controlId);
    Control save(Control control);
}
