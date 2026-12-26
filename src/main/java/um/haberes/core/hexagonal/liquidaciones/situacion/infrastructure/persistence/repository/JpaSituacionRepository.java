package um.haberes.core.hexagonal.liquidaciones.situacion.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.situacion.infrastructure.persistence.entity.SituacionEntity;

public interface JpaSituacionRepository extends JpaRepository<SituacionEntity, Integer> {
}
