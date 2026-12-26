package um.haberes.core.hexagonal.liquidaciones.excluido.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.excluido.domain.model.Excluido;

public interface ExcluidoRepository {
    List<Excluido> findAllByAnhoAndMes(Integer anho, Integer mes);
    Optional<Excluido> findByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
    Optional<Excluido> findByExcluidoId(Long excluidoId);
    Excluido save(Excluido excluido);
    void deleteByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
}
