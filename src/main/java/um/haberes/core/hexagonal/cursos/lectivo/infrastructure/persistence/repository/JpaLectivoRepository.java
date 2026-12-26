package um.haberes.core.hexagonal.cursos.lectivo.infrastructure.persistence.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.cursos.lectivo.infrastructure.persistence.entity.LectivoEntity;

public interface JpaLectivoRepository extends JpaRepository<LectivoEntity, Integer> {
    Optional<LectivoEntity> findByLectivoId(Integer lectivoId);
}
