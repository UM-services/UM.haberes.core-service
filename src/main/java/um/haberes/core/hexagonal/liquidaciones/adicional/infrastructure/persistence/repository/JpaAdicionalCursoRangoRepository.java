package um.haberes.core.hexagonal.liquidaciones.adicional.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.adicional.infrastructure.persistence.entity.AdicionalCursoRangoEntity;

public interface JpaAdicionalCursoRangoRepository extends JpaRepository<AdicionalCursoRangoEntity, Long> {
    List<AdicionalCursoRangoEntity> findAllByAdicionalCursoTablaIdOrderByHorasDesde(Long adicionalCursoTablaId);
    Optional<AdicionalCursoRangoEntity> findByAdicionalCursoRangoId(Long adicionalCursoRangoId);
    void deleteByAdicionalCursoRangoId(Long adicionalCursoRangoId);
}
