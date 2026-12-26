package um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.persistence.entity.AsignadoCategoriaEntity;

@Repository
public interface JpaAsignadoCategoriaRepository extends JpaRepository<AsignadoCategoriaEntity, String> {
    List<AsignadoCategoriaEntity> findAllByDependenciaIdAndCategoriaId(Integer dependenciaId, Integer categoriaId, Sort sort);
}
