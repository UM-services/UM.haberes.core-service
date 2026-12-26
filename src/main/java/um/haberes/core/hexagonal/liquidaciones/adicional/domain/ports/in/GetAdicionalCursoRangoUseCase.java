package um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.AdicionalCursoRango;

public interface GetAdicionalCursoRangoUseCase {
    List<AdicionalCursoRango> findAllByAdicionalCursoTabla(Long adicionalCursoTablaId);
    AdicionalCursoRango findByAdicionalCursoRangoId(Long adicionalCursoRangoId);
}
