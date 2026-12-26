package um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.model.LegajoBanco;

public interface LegajoBancoRepository {
    List<LegajoBanco> findAllByLegajoIdOrderByAnhoDescMesDescCbuAsc(Long legajoId);
    List<LegajoBanco> findAllByLegajoIdAndAnhoAndMesAndCbuLike(Long legajoId, Integer anho, Integer mes, String cbu);
    List<LegajoBanco> findAllByLegajoIdAndAnhoAndMesAndCbuNotLike(Long legajoId, Integer anho, Integer mes, String cbu);
    List<LegajoBanco> findAllByAnhoAndMes(Integer anho, Integer mes);
    List<LegajoBanco> findAllByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
    List<LegajoBanco> findAllByLegajoIdInAndAnhoAndMes(List<Long> legajoIds, Integer anho, Integer mes);
    List<LegajoBanco> findHistorialBasicoByLegajoIds(List<Long> legajoIds);
    List<LegajoBanco> findAllByLegajoIdInAndAnhoAndMesAndCbuLike(List<Long> legajoIds, Integer anho, Integer mes, String cbu);
    List<LegajoBanco> findAllByLegajoIdInAndAnhoAndMesAndCbuNotLike(List<Long> legajoIds, Integer anho, Integer mes, String cbu);
    Optional<LegajoBanco> findByLegajoIdAndAnhoAndMesAndResto(Long legajoId, Integer anho, Integer mes, Byte resto);
    List<LegajoBanco> findAllByLegajoIdInAndAnhoAndMesAndResto(List<Long> legajoIds, Integer anho, Integer mes, Byte resto);
    Optional<LegajoBanco> findByLegajoBancoId(Long legajoBancoId);
    Optional<LegajoBanco> findTopByLegajoIdOrderByAnhoDescMesDesc(Long legajoId);
    Optional<LegajoBanco> findByLegajoIdAndAnhoAndMesAndCbu(Long legajoId, Integer anho, Integer mes, String cbu);
    void deleteAllByAnhoAndMes(Integer anho, Integer mes);
    void deleteByLegajoBancoId(Long legajoBancoId);
    LegajoBanco save(LegajoBanco legajoBanco);
}
