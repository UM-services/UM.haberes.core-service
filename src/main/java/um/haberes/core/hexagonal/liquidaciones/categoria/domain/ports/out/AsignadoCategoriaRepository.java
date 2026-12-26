package um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.AsignadoCategoria;

public interface AsignadoCategoriaRepository {
    List<AsignadoCategoria> findAllByDependenciaIdAndCategoriaId(Integer dependenciaId, Integer categoriaId);
}
