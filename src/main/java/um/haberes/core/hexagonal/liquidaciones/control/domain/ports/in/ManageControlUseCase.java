package um.haberes.core.hexagonal.liquidaciones.control.domain.ports.in;

import um.haberes.core.hexagonal.liquidaciones.control.domain.model.Control;

public interface ManageControlUseCase {
    Control add(Control control);
    Control update(Control control, Long controlId);
    Control copiarPeriodo(Integer anho, Integer mes);
}
