package um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.model.LegajoControl;

public interface ManageLegajoControlUseCase {
    LegajoControl add(LegajoControl legajoControl);
    LegajoControl update(LegajoControl legajoControl, Long legajoControlId);
    LegajoControl save(LegajoControl legajoControl);
    List<LegajoControl> saveAll(List<LegajoControl> legajos);
}
