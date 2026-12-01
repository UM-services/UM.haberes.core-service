package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.EstadoAsientoSueldosJob;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.entity.AsientoSueldosJobEntity;

@Repository
public interface JpaAsientoSueldosJobRepository
        extends JpaRepository<AsientoSueldosJobEntity, String> {

    Optional<AsientoSueldosJobEntity> findFirstByEstadoOrderByCreatedAsc(EstadoAsientoSueldosJob estado);

    Optional<AsientoSueldosJobEntity> findFirstByAnhoAndMesAndEstadoInOrderByCreatedDesc(
            Integer anho, Integer mes, Collection<EstadoAsientoSueldosJob> estados);

    boolean existsByAnhoAndMesAndEstadoIn(Integer anho, Integer mes,
            Collection<EstadoAsientoSueldosJob> estados);

    List<AsientoSueldosJobEntity> findTop20ByAnhoAndMesOrderByCreatedDesc(Integer anho, Integer mes);

    List<AsientoSueldosJobEntity> findAllByEstadoAndHeartbeatBefore(
            EstadoAsientoSueldosJob estado, LocalDateTime heartbeat);

    List<AsientoSueldosJobEntity> findAllByEstado(EstadoAsientoSueldosJob estado);

    List<AsientoSueldosJobEntity> findAllByEstadoInAndFinalizadoBefore(
            Collection<EstadoAsientoSueldosJob> estados, LocalDateTime finalizado);
}
