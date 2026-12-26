package um.haberes.core.hexagonal.liquidaciones.excluido.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.excluido.infrastructure.persistence.entity.ExcluidoEntity;

public interface JpaExcluidoRepository extends JpaRepository<ExcluidoEntity, Long> {
    List<ExcluidoEntity> findAllByAnhoAndMes(Integer anho, Integer mes);
    Optional<ExcluidoEntity> findByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
    Optional<ExcluidoEntity> findByExcluidoId(Long excluidoId);
    void deleteByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
}
