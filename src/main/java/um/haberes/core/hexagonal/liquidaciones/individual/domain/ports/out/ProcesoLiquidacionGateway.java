package um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out;

public interface ProcesoLiquidacionGateway {

    void liquidar(Long legajoId, Integer anho, Integer mes, boolean forzar);

    void eliminarLiquidacion(Long legajoId, Integer anho, Integer mes, boolean forzar);

    void generarCargos(Long legajoId, Integer anho, Integer mes);
}
