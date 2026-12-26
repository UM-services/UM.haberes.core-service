package um.haberes.core.hexagonal.liquidaciones.proceso.domain.ports.in;

public interface EjecutarLiquidacionLegacyUseCase {
    void liquidacionByLegajoId(Long legajoId, Integer anho, Integer mes, Boolean force);
    void deleteLiquidacionByLegajoId(Long legajoId, Integer anho, Integer mes, Boolean force);
}
