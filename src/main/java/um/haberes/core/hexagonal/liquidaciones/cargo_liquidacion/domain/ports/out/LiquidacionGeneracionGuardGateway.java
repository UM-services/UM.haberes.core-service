package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out;

public interface LiquidacionGeneracionGuardGateway {
    boolean legajoAcreditado(Long legajoId, Integer anho, Integer mes);
    boolean hayAcreditadasEnPeriodo(Integer anho, Integer mes);
}
