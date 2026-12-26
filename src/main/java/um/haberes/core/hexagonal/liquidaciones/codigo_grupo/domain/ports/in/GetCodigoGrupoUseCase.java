package um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo;

public interface GetCodigoGrupoUseCase {
    List<CodigoGrupo> findAll();
    List<CodigoGrupo> findAllByNoRemunerativo(Byte noRemunerativo);
    List<CodigoGrupo> findAllByRemunerativo(Byte remunerativo);
    List<CodigoGrupo> findAllByDeduccion(Byte deduccion);
    CodigoGrupo findByCodigoId(Integer codigoId);
    String version();
}
