package um.haberes.core.hexagonal.liquidaciones.antiguedad.infrastructure.persistence.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.infrastructure.persistence.entity.AntiguedadPeriodoEntity;

public interface JpaAntiguedadPeriodoRepository extends JpaRepository<AntiguedadPeriodoEntity, Long> {
    Optional<AntiguedadPeriodoEntity> findTopByLegajoIdAndPeriodoLessThanOrderByPeriodoDesc(Long legajoId, Long periodo);
    Optional<AntiguedadPeriodoEntity> findTopByLegajoIdAndPeriodoLessThanEqualOrderByPeriodoDesc(Long legajoId, Long periodo);
}
