package um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.persistence.entity.ReciboLoteItemEntity;

@Repository
public interface JpaReciboLoteItemRepository extends JpaRepository<ReciboLoteItemEntity, Long> {

    List<ReciboLoteItemEntity> findAllByJobIdOrderByLegajoIdAsc(String jobId);

    List<ReciboLoteItemEntity> findAllByJobIdAndReciboIdIsNotNullOrderByLegajoIdAsc(String jobId);
}
