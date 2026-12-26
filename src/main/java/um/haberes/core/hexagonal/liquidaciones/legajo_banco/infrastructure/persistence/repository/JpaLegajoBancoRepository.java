package um.haberes.core.hexagonal.liquidaciones.legajo_banco.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.infrastructure.persistence.entity.LegajoBancoEntity;

public interface JpaLegajoBancoRepository extends JpaRepository<LegajoBancoEntity, Long> {
    List<LegajoBancoEntity> findAllByLegajoIdOrderByAnhoDescMesDescCbuAsc(Long legajoId);
    List<LegajoBancoEntity> findAllByLegajoIdAndAnhoAndMesAndCbuLike(Long legajoId, Integer anho, Integer mes, String cbu);
    List<LegajoBancoEntity> findAllByLegajoIdAndAnhoAndMesAndCbuNotLike(Long legajoId, Integer anho, Integer mes, String cbu);
    List<LegajoBancoEntity> findAllByAnhoAndMes(Integer anho, Integer mes);
    List<LegajoBancoEntity> findAllByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
    List<LegajoBancoEntity> findAllByLegajoIdInAndAnhoAndMes(List<Long> legajoIds, Integer anho, Integer mes);
    List<LegajoBancoEntity> findAllByLegajoIdInOrderByLegajoIdAscAnhoDescMesDescLegajoBancoIdAsc(List<Long> legajoIds);
    List<LegajoBancoEntity> findAllByLegajoIdInAndAnhoAndMesAndCbuLike(List<Long> legajoIds, Integer anho, Integer mes, String cbu);
    List<LegajoBancoEntity> findAllByLegajoIdInAndAnhoAndMesAndCbuNotLike(List<Long> legajoIds, Integer anho, Integer mes, String cbu);
    Optional<LegajoBancoEntity> findByLegajoIdAndAnhoAndMesAndResto(Long legajoId, Integer anho, Integer mes, Byte resto);
    List<LegajoBancoEntity> findAllByLegajoIdInAndAnhoAndMesAndResto(List<Long> legajoIds, Integer anho, Integer mes, Byte resto);
    Optional<LegajoBancoEntity> findByLegajoBancoId(Long legajoBancoId);
    Optional<LegajoBancoEntity> findTopByLegajoIdOrderByAnhoDescMesDesc(Long legajoId);
    Optional<LegajoBancoEntity> findByLegajoIdAndAnhoAndMesAndCbu(Long legajoId, Integer anho, Integer mes, String cbu);
    void deleteAllByAnhoAndMes(Integer anho, Integer mes);
    void deleteByLegajoBancoId(Long legajoBancoId);
}
