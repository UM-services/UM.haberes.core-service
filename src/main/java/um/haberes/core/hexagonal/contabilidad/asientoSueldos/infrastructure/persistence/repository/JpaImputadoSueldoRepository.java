package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.entity.ImputadoSueldoEntity;

public interface JpaImputadoSueldoRepository extends JpaRepository<ImputadoSueldoEntity, String> {
    List<ImputadoSueldoEntity> findAllByAnhoAndMes(Integer anho, Integer mes);
}
