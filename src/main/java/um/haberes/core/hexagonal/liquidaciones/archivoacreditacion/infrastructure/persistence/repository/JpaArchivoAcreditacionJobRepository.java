package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.persistence.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.BancoArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.EstadoArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.persistence.entity.ArchivoAcreditacionJobEntity;

@Repository
public interface JpaArchivoAcreditacionJobRepository
        extends JpaRepository<ArchivoAcreditacionJobEntity, String> {

    Optional<ArchivoAcreditacionJobEntity> findFirstByEstadoOrderByCreatedAsc(EstadoArchivoAcreditacionJob estado);

    Optional<ArchivoAcreditacionJobEntity> findFirstByAnhoAndMesAndBancoAndEstadoInOrderByCreatedDesc(
            Integer anho, Integer mes, BancoArchivoAcreditacion banco,
            Collection<EstadoArchivoAcreditacionJob> estados);

    List<ArchivoAcreditacionJobEntity> findTop20ByAnhoAndMesAndBancoOrderByCreatedDesc(
            Integer anho, Integer mes, BancoArchivoAcreditacion banco);

    Optional<ArchivoAcreditacionJobEntity> findFirstByAnhoAndMesAndFechaPagoAndBancoAndCompletoTrueAndEstadoOrderByFinalizadoDesc(
            Integer anho, Integer mes, LocalDateTime fechaPago, BancoArchivoAcreditacion banco,
            EstadoArchivoAcreditacionJob estado);

    List<ArchivoAcreditacionJobEntity> findAllByEstadoAndHeartbeatBefore(
            EstadoArchivoAcreditacionJob estado, LocalDateTime heartbeat);

    List<ArchivoAcreditacionJobEntity> findAllByEstado(EstadoArchivoAcreditacionJob estado);

    List<ArchivoAcreditacionJobEntity> findAllByEstadoInAndFinalizadoBefore(
            Collection<EstadoArchivoAcreditacionJob> estados, LocalDateTime finalizado);

    boolean existsByAnhoAndMesAndBancoAndEstadoIn(Integer anho, Integer mes, BancoArchivoAcreditacion banco,
            Collection<EstadoArchivoAcreditacionJob> estados);
}
