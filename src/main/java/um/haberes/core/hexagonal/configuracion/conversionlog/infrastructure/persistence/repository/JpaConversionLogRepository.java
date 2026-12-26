package um.haberes.core.hexagonal.configuracion.conversionlog.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.configuracion.conversionlog.infrastructure.persistence.entity.ConversionLogEntity;

public interface JpaConversionLogRepository extends JpaRepository<ConversionLogEntity, Long> {
}
