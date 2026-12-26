package um.haberes.core.hexagonal.cursos.curso_cargo.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.haberes.core.hexagonal.cursos.curso_cargo.infrastructure.persistence.entity.LegajoCursoCantidadEntity;

@Repository
public interface JpaLegajoCursoCantidadRepository extends JpaRepository<LegajoCursoCantidadEntity, String> {
    List<LegajoCursoCantidadEntity> findAllByAnhoAndMes(Integer anho, Integer mes);
}
