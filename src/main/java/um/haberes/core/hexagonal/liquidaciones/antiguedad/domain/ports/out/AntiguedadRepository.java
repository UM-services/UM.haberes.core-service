package um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.Antiguedad;

public interface AntiguedadRepository {
    List<Antiguedad> findAllByAnhoAndMes(Integer anho, Integer mes, Integer limit);
    Optional<Antiguedad> findByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes);
    List<Antiguedad> findAllByLegajoIdInAndAnhoAndMes(List<Long> legajoIds, Integer anho, Integer mes);
    Optional<Antiguedad> findByAntiguedadId(Long antiguedadId);
    Antiguedad save(Antiguedad antiguedad);
    List<Antiguedad> saveAll(List<Antiguedad> antiguedades);
}
