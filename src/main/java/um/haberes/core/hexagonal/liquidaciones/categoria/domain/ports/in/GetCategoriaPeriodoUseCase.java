package um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in;

import java.util.List;
import java.util.Set;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.CategoriaPeriodo;

public interface GetCategoriaPeriodoUseCase {
    List<CategoriaPeriodo> findAllByAnhoAndMes(Integer anho, Integer mes);
    List<CategoriaPeriodo> findAllByCategoriaIdsAndPeriodo(Set<Integer> categoriaIds, Integer anho, Integer mes);
    CategoriaPeriodo findByUnique(Integer categoriaId, Integer anho, Integer mes);
}
