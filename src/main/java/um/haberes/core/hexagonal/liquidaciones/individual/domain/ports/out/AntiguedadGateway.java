package um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out;

import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.AntiguedadView;

public interface AntiguedadGateway {

    AntiguedadView porLegajo(Long legajoId, Integer anho, Integer mes);
}
