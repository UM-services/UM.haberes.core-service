package um.haberes.core.hexagonal.liquidaciones.legajo_control.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.infrastructure.persistence.entity.LegajoControlEntity;

public interface JpaLegajoControlRepository extends JpaRepository<LegajoControlEntity, Long> {
    List<LegajoControlEntity> findAllByAnhoAndMes(Integer anho, Integer mes);
    List<LegajoControlEntity> findAllByAnhoAndMesAndLiquidadoOrderByLegajoId(Integer anho, Integer mes, Byte liquidado);
    Optional<LegajoControlEntity> findByLegajoControlId(Long legajoControlId);
    Optional<LegajoControlEntity> findByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
    List<LegajoControlEntity> findAllByLegajoIdInAndAnhoAndMes(List<Long> legajoIds, Integer anho, Integer mes);
}
