package um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.out;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.AdicionalCursoTabla;

public interface AdicionalCursoTablaRepository {
    List<AdicionalCursoTabla> findAll();
    Optional<AdicionalCursoTabla> findByAdicionalCursoTablaId(Long adicionalCursoTablaId);
    Optional<AdicionalCursoTabla> findByFacultadIdAndGeograficaIdIsNullAndPeriodoDesdeLessThanEqualAndPeriodoHastaGreaterThanEqual(Integer facultadId, Long periodoDesde, Long periodoHasta);
    Optional<AdicionalCursoTabla> findByFacultadIdAndGeograficaIdAndPeriodoDesdeLessThanEqualAndPeriodoHastaGreaterThanEqual(Integer facultadId, Integer geograficaId, Long periodoDesde, Long periodoHasta);
    List<AdicionalCursoTabla> findAllByFacultadIdInAndPeriodoDesdeLessThanEqualAndPeriodoHastaGreaterThanEqual(Set<Integer> facultadIds, Long periodoDesde, Long periodoHasta);
}
