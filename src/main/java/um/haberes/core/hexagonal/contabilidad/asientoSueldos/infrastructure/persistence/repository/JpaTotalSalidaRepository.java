package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.entity.TotalSalidaEntity;

public interface JpaTotalSalidaRepository extends JpaRepository<TotalSalidaEntity, String> {
    Optional<TotalSalidaEntity> findByAnhoAndMes(Integer anho, Integer mes);
}
