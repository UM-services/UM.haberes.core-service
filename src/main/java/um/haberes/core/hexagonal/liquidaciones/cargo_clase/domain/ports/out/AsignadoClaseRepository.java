package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.AsignadoClase;

public interface AsignadoClaseRepository {
    List<AsignadoClase> findAllByDependenciaIdAndCargoClaseId(Integer dependenciaId, Long cargoClaseId);
}
