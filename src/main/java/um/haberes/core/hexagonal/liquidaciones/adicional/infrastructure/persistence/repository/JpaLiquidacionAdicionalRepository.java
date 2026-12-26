package um.haberes.core.hexagonal.liquidaciones.adicional.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.adicional.infrastructure.persistence.entity.LiquidacionAdicionalEntity;

public interface JpaLiquidacionAdicionalRepository extends JpaRepository<LiquidacionAdicionalEntity, Long> {
    List<LiquidacionAdicionalEntity> findAllByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
    List<LiquidacionAdicionalEntity> findAllByLegajoIdInAndAnhoAndMes(List<Long> legajoIds, Integer anho, Integer mes);
    List<LiquidacionAdicionalEntity> findAllByAnhoAndMes(Integer anho, Integer mes);
    Optional<LiquidacionAdicionalEntity> findByLegajoIdAndAnhoAndMesAndDependenciaId(Long legajoId, Integer anho, Integer mes, Integer dependenciaId);
    void deleteAllByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
}
