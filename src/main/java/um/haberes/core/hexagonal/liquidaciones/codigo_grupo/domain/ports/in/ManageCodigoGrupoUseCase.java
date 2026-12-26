package um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.ports.in;

import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo;

public interface ManageCodigoGrupoUseCase {
    CodigoGrupo add(CodigoGrupo codigoGrupo);
    CodigoGrupo update(CodigoGrupo codigoGrupo, Integer codigoId);
}
