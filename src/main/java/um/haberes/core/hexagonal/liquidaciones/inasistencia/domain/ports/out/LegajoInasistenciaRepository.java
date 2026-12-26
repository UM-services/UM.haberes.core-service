package um.haberes.core.hexagonal.liquidaciones.inasistencia.domain.ports.out;

import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.inasistencia.domain.model.LegajoInasistencia;

public interface LegajoInasistenciaRepository {
    Optional<LegajoInasistencia> findByLegajoIdAndAnhoAndMesAndFacultadIdAndGeograficaId(
            Long legajoId, Integer anho, Integer mes, Integer facultadId, Integer geograficaId);
}
