package um.haberes.core.hexagonal.liquidaciones.inasistencia.domain.ports.in;

import um.haberes.core.hexagonal.liquidaciones.inasistencia.domain.model.InasistenciaDescuento;

public interface GetInasistenciaDescuentoUseCase {
    InasistenciaDescuento findByInasistencias(Integer facultadId, Integer geograficaId, Integer inasistencias);
}
