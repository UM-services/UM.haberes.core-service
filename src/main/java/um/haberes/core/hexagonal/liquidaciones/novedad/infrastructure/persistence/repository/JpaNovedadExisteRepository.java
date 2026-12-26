package um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.entity.NovedadExisteEntity;

public interface JpaNovedadExisteRepository extends JpaRepository<NovedadExisteEntity, String> {
    List<NovedadExisteEntity> findAllByAnhoAndMes(Integer anho, Integer mes);
}
