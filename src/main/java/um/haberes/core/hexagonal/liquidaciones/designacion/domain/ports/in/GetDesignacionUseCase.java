package um.haberes.core.hexagonal.liquidaciones.designacion.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.designacion.domain.model.Designacion;

public interface GetDesignacionUseCase {
    List<Designacion> findAllAsignables();
    List<Integer> categoriasAsignadas();
    Designacion findByDesignacionTipoIdAndCargoTipoIdAndAnualAndSemestral(
            Integer designacionTipoId, Integer cargoTipoId, Byte anual, Byte semestral);
}
