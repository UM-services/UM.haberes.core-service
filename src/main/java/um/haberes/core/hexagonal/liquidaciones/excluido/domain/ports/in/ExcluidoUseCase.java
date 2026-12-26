package um.haberes.core.hexagonal.liquidaciones.excluido.domain.ports.in;

import java.util.List;
import um.haberes.core.hexagonal.liquidaciones.excluido.domain.model.Excluido;

public interface ExcluidoUseCase {
    List<Excluido> findAllByPeriodo(Integer anho, Integer mes);
    Excluido findByUnique(Long legajoId, Integer anho, Integer mes);
    Excluido add(Excluido excluido);
    Excluido update(Excluido excluido, Long excluidoId);
    void deleteByUnique(Long legajoId, Integer anho, Integer mes);
}
