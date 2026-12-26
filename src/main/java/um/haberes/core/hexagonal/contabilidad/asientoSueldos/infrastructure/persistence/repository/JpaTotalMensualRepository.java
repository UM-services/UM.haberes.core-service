package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.entity.TotalMensualEntity;

public interface JpaTotalMensualRepository extends JpaRepository<TotalMensualEntity, String> {
    List<TotalMensualEntity> findAllByAnhoAndMes(Integer anho, Integer mes);
    Optional<TotalMensualEntity> findByAnhoAndMesAndCodigoId(Integer anho, Integer mes, Integer codigoId);
}
