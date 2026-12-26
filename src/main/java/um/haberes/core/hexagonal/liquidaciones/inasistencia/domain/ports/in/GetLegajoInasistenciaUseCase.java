package um.haberes.core.hexagonal.liquidaciones.inasistencia.domain.ports.in;

public interface GetLegajoInasistenciaUseCase {
    Integer getInasistenciasPorPeriodo(Long legajoId, Integer anho, Integer mes, Integer facultadId, Integer geograficaId);
}
