package um.haberes.core.hexagonal.liquidaciones.inasistencia.infrastructure.persistence.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.inasistencia.infrastructure.persistence.entity.LegajoInasistenciaEntity;

public interface JpaLegajoInasistenciaRepository extends JpaRepository<LegajoInasistenciaEntity, Long> {
    Optional<LegajoInasistenciaEntity> findByLegajoIdAndAnhoAndMesAndFacultadIdAndGeograficaId(
            Long legajoId, Integer anho, Integer mes, Integer facultadId, Integer geograficaId);
}
