package um.haberes.core.hexagonal.liquidaciones.antiguedad.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.infrastructure.persistence.entity.AntiguedadEntity;

public interface JpaAntiguedadRepository extends JpaRepository<AntiguedadEntity, Long> {
    List<AntiguedadEntity> findAllByAnhoAndMes(Integer anho, Integer mes, Pageable pageable);
    Optional<AntiguedadEntity> findByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
    List<AntiguedadEntity> findAllByLegajoIdInAndAnhoAndMes(List<Long> legajoIds, Integer anho, Integer mes);
    Optional<AntiguedadEntity> findByAntiguedadId(Long antiguedadId);
}
