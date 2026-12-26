package um.haberes.core.hexagonal.cursos.curso.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.cursos.curso.infrastructure.persistence.entity.NivelEntity;

public interface JpaNivelRepository extends JpaRepository<NivelEntity, Integer> {
}
