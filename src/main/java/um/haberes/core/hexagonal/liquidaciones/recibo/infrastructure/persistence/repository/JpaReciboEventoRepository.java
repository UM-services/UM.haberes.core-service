package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.persistence.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.persistence.entity.ReciboEventoEntity;

@Repository
public interface JpaReciboEventoRepository extends JpaRepository<ReciboEventoEntity, Long> {

    List<ReciboEventoEntity> findAllByReciboIdOrderByFechaAsc(Long reciboId);
}
