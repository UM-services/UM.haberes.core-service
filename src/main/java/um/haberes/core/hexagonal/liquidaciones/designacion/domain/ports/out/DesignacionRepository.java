package um.haberes.core.hexagonal.liquidaciones.designacion.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.designacion.domain.model.Designacion;

public interface DesignacionRepository {
    List<Designacion> findAllByCategoriaIdNotNull();
    Optional<Designacion> findByDesignacionTipoIdAndCargoTipoIdAndAnualAndSemestral(
            Integer designacionTipoId, Integer cargoTipoId, Byte anual, Byte semestral);
}
