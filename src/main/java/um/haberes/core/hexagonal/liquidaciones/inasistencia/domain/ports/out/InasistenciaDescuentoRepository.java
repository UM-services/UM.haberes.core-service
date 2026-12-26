package um.haberes.core.hexagonal.liquidaciones.inasistencia.domain.ports.out;

import java.util.Optional;
import um.haberes.core.hexagonal.liquidaciones.inasistencia.domain.model.InasistenciaDescuento;

public interface InasistenciaDescuentoRepository {
    Optional<InasistenciaDescuento> findByFacultadIdAndGeograficaIdAndDesdeGreaterThanEqualAndHastaLessThanEqual(
            Integer facultadId, Integer geograficaId, Integer inasistenciasMin, Integer inasistenciasMay);
}
