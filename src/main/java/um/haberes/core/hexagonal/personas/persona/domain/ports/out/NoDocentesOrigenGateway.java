package um.haberes.core.hexagonal.personas.persona.domain.ports.out;

import java.util.List;

public interface NoDocentesOrigenGateway {

    List<Integer> categoriaIdsNoDocentes();

    List<Long> legajoIdsLiquidados(Integer anho, Integer mes);

    List<Long> legajoIdsConCargos(List<Long> legajoIds, List<Integer> categoriaIds, Integer anho, Integer mes);
}
