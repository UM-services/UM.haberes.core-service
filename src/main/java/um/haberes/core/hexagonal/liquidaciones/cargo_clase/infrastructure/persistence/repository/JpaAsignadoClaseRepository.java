package um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.entity.AsignadoClaseEntity;

@Repository
public interface JpaAsignadoClaseRepository extends JpaRepository<AsignadoClaseEntity, String> {
    List<AsignadoClaseEntity> findAllByDependenciaIdAndCargoClaseId(Integer dependenciaId, Long cargoClaseId, Sort sort);
}
