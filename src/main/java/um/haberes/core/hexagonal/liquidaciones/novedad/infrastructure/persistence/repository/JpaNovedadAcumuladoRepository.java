package um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.entity.NovedadAcumuladoEntity;

@Repository
public interface JpaNovedadAcumuladoRepository extends JpaRepository<NovedadAcumuladoEntity, String> {
    List<NovedadAcumuladoEntity> findAllByCodigoIdAndAnhoAndMes(Integer codigoId, Integer anho, Integer mes);
}
