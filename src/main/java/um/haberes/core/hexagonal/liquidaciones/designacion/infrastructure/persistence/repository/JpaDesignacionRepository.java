package um.haberes.core.hexagonal.liquidaciones.designacion.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.designacion.infrastructure.persistence.entity.DesignacionEntity;

public interface JpaDesignacionRepository extends JpaRepository<DesignacionEntity, Integer> {
    List<DesignacionEntity> findAllByCategoriaIdNotNull();
    Optional<DesignacionEntity> findByDesignacionTipoIdAndCargoTipoIdAndAnualAndSemestral(
            Integer designacionTipoId, Integer cargoTipoId, Byte anual, Byte semestral);
}
