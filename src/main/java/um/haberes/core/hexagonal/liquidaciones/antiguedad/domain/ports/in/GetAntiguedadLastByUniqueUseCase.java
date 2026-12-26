package um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in;

import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.AntiguedadPeriodo;

public interface GetAntiguedadLastByUniqueUseCase {
    AntiguedadPeriodo findLastByUnique(Long legajoId, Integer anho, Integer mes);
}
