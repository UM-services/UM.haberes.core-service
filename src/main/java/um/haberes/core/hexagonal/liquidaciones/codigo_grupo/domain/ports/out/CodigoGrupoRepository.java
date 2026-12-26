package um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo;

public interface CodigoGrupoRepository {
    List<CodigoGrupo> findAll();
    List<CodigoGrupo> findAllByNoRemunerativoOrderByCodigoId(Byte noRemunerativo);
    List<CodigoGrupo> findAllByRemunerativoOrderByCodigoId(Byte remunerativo);
    List<CodigoGrupo> findAllByDeduccionOrderByCodigoId(Byte deduccion);
    Optional<CodigoGrupo> findByCodigoId(Integer codigoId);
    Optional<CodigoGrupo> findTopByOrderByUpdatedDesc();
    Optional<CodigoGrupo> findTopByOrderByCodigoIdDesc();
    long count();
    CodigoGrupo save(CodigoGrupo codigoGrupo);
}
