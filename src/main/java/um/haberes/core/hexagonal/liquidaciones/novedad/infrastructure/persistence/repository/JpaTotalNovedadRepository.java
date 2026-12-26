package um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.entity.TotalNovedadEntity;

@Repository
public interface JpaTotalNovedadRepository extends JpaRepository<TotalNovedadEntity, String> {
    List<TotalNovedadEntity> findAllByAnhoAndMes(Integer anho, Integer mes);
    Optional<TotalNovedadEntity> findByAnhoAndMesAndCodigoId(Integer anho, Integer mes, Integer codigoId);
}
