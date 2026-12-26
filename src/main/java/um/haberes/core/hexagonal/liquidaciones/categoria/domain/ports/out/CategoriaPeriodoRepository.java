package um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.out;

import java.util.List;
import java.util.Set;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.CategoriaPeriodo;

public interface CategoriaPeriodoRepository {
    void upsert(Categoria categoria, Integer anho, Integer mes);
    void upsertAll(List<Categoria> categorias, Integer anho, Integer mes);
    List<Integer> findNoDocenteCategoriaIdsByPeriodo(Integer anho, Integer mes);
    List<CategoriaPeriodo> findAllByAnhoAndMes(Integer anho, Integer mes);
    List<CategoriaPeriodo> findAllByCategoriaIdsAndPeriodo(Set<Integer> categoriaIds, Integer anho, Integer mes);
    CategoriaPeriodo findByUnique(Integer categoriaId, Integer anho, Integer mes);
    CategoriaPeriodo add(CategoriaPeriodo categoriaPeriodo);
    CategoriaPeriodo update(CategoriaPeriodo categoriaPeriodo, Long categoriaPeriodoId);
    List<CategoriaPeriodo> saveAll(List<CategoriaPeriodo> categoriaPeriodos);
}
