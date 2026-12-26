package um.haberes.core.hexagonal.liquidaciones.proceso.domain.ports.in;

public interface EjecutarProcesoLiquidacionUseCase {

    void liquidar(Long legajoId, Integer anho, Integer mes, boolean forzar);

    void eliminarLiquidacion(Long legajoId, Integer anho, Integer mes, boolean forzar);

    void generarCargos(Long legajoId, Integer anho, Integer mes);
}
