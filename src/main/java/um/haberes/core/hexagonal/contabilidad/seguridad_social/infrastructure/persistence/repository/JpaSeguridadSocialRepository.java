package um.haberes.core.hexagonal.contabilidad.seguridad_social.infrastructure.persistence.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.contabilidad.seguridad_social.infrastructure.persistence.entity.SeguridadSocialEntity;

public interface JpaSeguridadSocialRepository extends JpaRepository<SeguridadSocialEntity, Long> {
    Optional<SeguridadSocialEntity> findByAnhoAndMes(Integer anho, Integer mes);
    Optional<SeguridadSocialEntity> findBySeguridadSocialId(Long seguridadSocialId);
}
