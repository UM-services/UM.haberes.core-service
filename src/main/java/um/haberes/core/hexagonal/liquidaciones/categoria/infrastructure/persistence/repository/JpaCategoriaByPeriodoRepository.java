package um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.persistence.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.persistence.entity.CategoriaByPeriodoEntity;

public interface JpaCategoriaByPeriodoRepository extends JpaRepository<CategoriaByPeriodoEntity, String> {
    List<CategoriaByPeriodoEntity> findAllByAnhoAndMesAndCategoriaIdIn(Integer anho, Integer mes, List<Integer> categorias);
}
