package um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.CategoriaPeriodo;

public interface ManageCategoriaPeriodoUseCase {
    CategoriaPeriodo add(CategoriaPeriodo categoriaPeriodo);
    CategoriaPeriodo update(CategoriaPeriodo categoriaPeriodo, Long categoriaPeriodoId);
    List<CategoriaPeriodo> saveAll(List<CategoriaPeriodo> categoriaPeriodos);
}
