package um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.categoria.infrastructure.persistence.entity.CategoriaPeriodoEntity;

public interface JpaCategoriaPeriodoRepository extends JpaRepository<CategoriaPeriodoEntity, Long> {
    List<CategoriaPeriodoEntity> findAllByAnhoAndMes(Integer anho, Integer mes);
    Optional<CategoriaPeriodoEntity> findByCategoriaPeriodoId(Long categoriaPeriodoId);
    Optional<CategoriaPeriodoEntity> findByCategoriaIdAndAnhoAndMes(Integer categoriaId, Integer anho, Integer mes);
    void deleteAllByAnhoAndMes(Integer anho, Integer mes);
    List<CategoriaPeriodoEntity> findAllByCategoriaIdInAndAnhoAndMes(Set<Integer> categoriaIds, Integer anho, Integer mes);
}
