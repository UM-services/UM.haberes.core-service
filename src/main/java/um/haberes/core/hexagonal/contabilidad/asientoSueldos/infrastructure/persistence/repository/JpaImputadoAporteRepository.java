package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.entity.ImputadoAporteEntity;

public interface JpaImputadoAporteRepository extends JpaRepository<ImputadoAporteEntity, String> {
    List<ImputadoAporteEntity> findAllByAnhoAndMes(Integer anho, Integer mes);
}
