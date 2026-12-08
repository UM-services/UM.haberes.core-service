package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.persistence.entity.ReciboEntity;

@Repository
public interface JpaReciboRepository extends JpaRepository<ReciboEntity, Long> {

    Optional<ReciboEntity> findByReciboId(Long reciboId);

    Optional<ReciboEntity> findByCodigoVerificacion(String codigoVerificacion);

    List<ReciboEntity> findAllByLegajoIdAndAnhoAndMesOrderByFechaEmisionDesc(
            Long legajoId, Integer anho, Integer mes);

    List<ReciboEntity> findAllByAnhoAndMesOrderByFechaEmisionDesc(Integer anho, Integer mes);

    long countByAnhoAndMesAndTipo(Integer anho, Integer mes, String tipo);
}
