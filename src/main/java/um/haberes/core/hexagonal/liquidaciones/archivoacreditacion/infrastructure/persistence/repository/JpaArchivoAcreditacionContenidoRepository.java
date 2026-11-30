package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.persistence.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.persistence.entity.ArchivoAcreditacionContenidoEntity;

@Repository
public interface JpaArchivoAcreditacionContenidoRepository
        extends JpaRepository<ArchivoAcreditacionContenidoEntity, String> {

    Optional<ArchivoAcreditacionContenidoEntity> findByJobId(String jobId);

    boolean existsByJobId(String jobId);

    void deleteAllByCreatedBefore(LocalDateTime created);
}
