package um.haberes.core.hexagonal.liquidaciones.antiguedad.infrastructure.persistence.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.infrastructure.persistence.entity.AntiguedadLimiteEntity;

public interface JpaAntiguedadLimiteRepository extends JpaRepository<AntiguedadLimiteEntity, Integer> {
    Optional<AntiguedadLimiteEntity> findByDesdeLessThanEqualAndHastaGreaterThanEqual(Integer meses, Integer meses2);
}
