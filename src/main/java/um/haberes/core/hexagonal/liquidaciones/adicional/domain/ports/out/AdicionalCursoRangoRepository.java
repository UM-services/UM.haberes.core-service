package um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.AdicionalCursoRango;

public interface AdicionalCursoRangoRepository {
    List<AdicionalCursoRango> findAllByAdicionalCursoTablaIdOrderByHorasDesde(Long adicionalCursoTablaId);
    Optional<AdicionalCursoRango> findByAdicionalCursoRangoId(Long adicionalCursoRangoId);
    AdicionalCursoRango save(AdicionalCursoRango adicionalCursoRango);
    void deleteByAdicionalCursoRangoId(Long adicionalCursoRangoId);
}
