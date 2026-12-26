package um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.persistence.repository;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.persistence.entity.CategoriaSearchEntity;

public interface JpaCategoriaSearchRepository extends JpaRepository<CategoriaSearchEntity, Integer> {
    List<CategoriaSearchEntity> findTop50BySearchLike(String string, Sort ascending);
}
