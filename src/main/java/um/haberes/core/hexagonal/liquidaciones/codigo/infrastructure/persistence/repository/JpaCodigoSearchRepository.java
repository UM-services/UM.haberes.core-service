package um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.entity.CodigoSearchEntity;

public interface JpaCodigoSearchRepository extends JpaRepository<CodigoSearchEntity, Integer> {
    List<CodigoSearchEntity> findTop50BySearchLikeOrderByNombre(String search);
}
