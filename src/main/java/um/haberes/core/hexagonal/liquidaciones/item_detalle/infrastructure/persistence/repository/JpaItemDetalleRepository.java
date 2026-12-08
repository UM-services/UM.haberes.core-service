package um.haberes.core.hexagonal.liquidaciones.item_detalle.infrastructure.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.infrastructure.persistence.entity.ItemDetalleEntity;

@Repository
public interface JpaItemDetalleRepository extends JpaRepository<ItemDetalleEntity, Long> {

    List<ItemDetalleEntity> findAllByLegajoIdAndAnhoAndMesOrderByOrdenAscCodigoIdAsc(
            Long legajoId, Integer anho, Integer mes);

    void deleteAllByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
}
