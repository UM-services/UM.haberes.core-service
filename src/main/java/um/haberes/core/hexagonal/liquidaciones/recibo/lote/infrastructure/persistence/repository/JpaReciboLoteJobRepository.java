package um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.persistence.entity.ReciboLoteJobEntity;

@Repository
public interface JpaReciboLoteJobRepository extends JpaRepository<ReciboLoteJobEntity, String> {
}
