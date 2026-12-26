package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.entity.ImputadoTotalEntity;

public interface JpaImputadoTotalRepository extends JpaRepository<ImputadoTotalEntity, String> {
    Optional<ImputadoTotalEntity> findByAnhoAndMes(Integer anho, Integer mes);
}
