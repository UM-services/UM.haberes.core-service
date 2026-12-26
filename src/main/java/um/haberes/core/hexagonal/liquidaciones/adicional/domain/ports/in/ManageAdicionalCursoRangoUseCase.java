package um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.in;

import um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.AdicionalCursoRango;

public interface ManageAdicionalCursoRangoUseCase {
    AdicionalCursoRango add(AdicionalCursoRango adicionalCursoRango);
    void deleteByAdicionalCursoRangoId(Long adicionalCursoRangoId);
}
