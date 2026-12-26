package um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.infrastructure.persistence.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.modo_liquidacion.infrastructure.persistence.entity.ModoLiquidacionEntity;

public interface JpaModoLiquidacionRepository extends JpaRepository<ModoLiquidacionEntity, Integer> {
    Optional<ModoLiquidacionEntity> findByModoLiquidacionId(Integer modoLiquidacionId);
}
