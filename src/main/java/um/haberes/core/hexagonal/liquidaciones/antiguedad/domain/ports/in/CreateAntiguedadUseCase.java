package um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.Antiguedad;

public interface CreateAntiguedadUseCase {
    Antiguedad add(Antiguedad antiguedad);
    List<Antiguedad> saveAll(List<Antiguedad> antiguedades);
}
