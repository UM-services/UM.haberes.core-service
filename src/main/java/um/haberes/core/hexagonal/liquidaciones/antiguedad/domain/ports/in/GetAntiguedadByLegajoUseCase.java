package um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in;

import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.AntiguedadView;

public interface GetAntiguedadByLegajoUseCase {
    AntiguedadView porLegajo(Long legajoId, Integer anho, Integer mes);
}
