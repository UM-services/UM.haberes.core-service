package um.haberes.core.hexagonal.liquidaciones.inasistencia.infrastructure.persistence.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.inasistencia.infrastructure.persistence.entity.InasistenciaDescuentoEntity;

public interface JpaInasistenciaDescuentoRepository extends JpaRepository<InasistenciaDescuentoEntity, Long> {
    Optional<InasistenciaDescuentoEntity> findByFacultadIdAndGeograficaIdAndDesdeGreaterThanEqualAndHastaLessThanEqual(
            Integer facultadId, Integer geograficaId, Integer inasistenciasMin, Integer inasistenciasMay);
}
