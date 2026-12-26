package um.haberes.core.hexagonal.liquidaciones.codigo_grupo.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.infrastructure.persistence.entity.CodigoGrupoEntity;

public interface JpaCodigoGrupoRepository extends JpaRepository<CodigoGrupoEntity, Integer> {
    List<CodigoGrupoEntity> findAllByNoRemunerativoOrderByCodigoId(Byte noRemunerativo);
    List<CodigoGrupoEntity> findAllByRemunerativoOrderByCodigoId(Byte remunerativo);
    List<CodigoGrupoEntity> findAllByDeduccionOrderByCodigoId(Byte deduccion);
    Optional<CodigoGrupoEntity> findByCodigoId(Integer codigoId);
    Optional<CodigoGrupoEntity> findTopByOrderByUpdatedDesc();
    Optional<CodigoGrupoEntity> findTopByOrderByCodigoIdDesc();
}
