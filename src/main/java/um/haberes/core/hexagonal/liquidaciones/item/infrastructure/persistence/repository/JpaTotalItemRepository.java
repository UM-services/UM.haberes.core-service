package um.haberes.core.hexagonal.liquidaciones.item.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.haberes.core.hexagonal.liquidaciones.item.infrastructure.persistence.entity.TotalItemEntity;

@Repository
public interface JpaTotalItemRepository extends JpaRepository<TotalItemEntity, String> {
    List<TotalItemEntity> findAllByAnhoAndMes(Integer anho, Integer mes);
    Optional<TotalItemEntity> findByAnhoAndMesAndCodigoId(Integer anho, Integer mes, Integer codigoId);
}
