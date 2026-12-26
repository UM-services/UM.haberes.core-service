package um.haberes.core.hexagonal.liquidaciones.bono.infrastructure.persistence.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.bono.infrastructure.persistence.entity.BonoImpresionEntity;

public interface JpaBonoImpresionRepository extends JpaRepository<BonoImpresionEntity, Long> {
    List<BonoImpresionEntity> findAllByLegajoIdAndAnhoAndMesOrderByFechaDesc(Long legajoId, Integer anho, Integer mes);
}
