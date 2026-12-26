package um.haberes.core.hexagonal.contabilidad.seguridad_social.domain.ports.in;

import java.util.Optional;
import um.haberes.core.hexagonal.contabilidad.seguridad_social.domain.model.SeguridadSocial;

public interface GetSeguridadSocialUseCase {
    SeguridadSocial findByUnique(Integer anho, Integer mes);
    Optional<SeguridadSocial> findByUniqueOpcional(Integer anho, Integer mes);
}
