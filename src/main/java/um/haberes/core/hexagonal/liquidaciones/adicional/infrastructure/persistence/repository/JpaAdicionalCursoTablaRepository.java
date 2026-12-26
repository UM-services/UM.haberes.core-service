package um.haberes.core.hexagonal.liquidaciones.adicional.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.adicional.infrastructure.persistence.entity.AdicionalCursoTablaEntity;

public interface JpaAdicionalCursoTablaRepository extends JpaRepository<AdicionalCursoTablaEntity, Long> {
    Optional<AdicionalCursoTablaEntity> findByAdicionalCursoTablaId(Long adicionalCursoTablaId);
    Optional<AdicionalCursoTablaEntity> findByFacultadIdAndGeograficaIdIsNullAndPeriodoDesdeLessThanEqualAndPeriodoHastaGreaterThanEqual(
            Integer facultadId, Long periodoDesde, Long periodoHasta);
    Optional<AdicionalCursoTablaEntity> findByFacultadIdAndGeograficaIdAndPeriodoDesdeLessThanEqualAndPeriodoHastaGreaterThanEqual(
            Integer facultadId, Integer geograficaId, Long periodoDesde, Long periodoHasta);
    List<AdicionalCursoTablaEntity> findAllByFacultadIdInAndPeriodoDesdeLessThanEqualAndPeriodoHastaGreaterThanEqual(
            Set<Integer> facultadIds, Long periodoDesde, Long periodoHasta);
}
