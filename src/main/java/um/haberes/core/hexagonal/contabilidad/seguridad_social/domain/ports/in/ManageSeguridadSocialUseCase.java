package um.haberes.core.hexagonal.contabilidad.seguridad_social.domain.ports.in;

import um.haberes.core.hexagonal.contabilidad.seguridad_social.domain.model.SeguridadSocial;

public interface ManageSeguridadSocialUseCase {
    SeguridadSocial add(SeguridadSocial seguridadSocial);
    SeguridadSocial update(SeguridadSocial seguridadSocial, Long seguridadSocialId);
}
