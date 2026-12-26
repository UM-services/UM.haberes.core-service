package um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in;

import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.Antiguedad;

public interface UpdateAntiguedadUseCase {
    Antiguedad update(Antiguedad antiguedad, Long antiguedadId);
}
