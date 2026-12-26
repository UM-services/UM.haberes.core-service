package um.haberes.core.hexagonal.contabilidad.seguridad_social.domain.ports.out;

import java.util.Optional;
import um.haberes.core.hexagonal.contabilidad.seguridad_social.domain.model.SeguridadSocial;

public interface SeguridadSocialRepository {
    Optional<SeguridadSocial> findByAnhoAndMes(Integer anho, Integer mes);
    Optional<SeguridadSocial> findBySeguridadSocialId(Long seguridadSocialId);
    SeguridadSocial save(SeguridadSocial seguridadSocial);
}
