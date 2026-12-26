package um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out;

public interface AcreditacionCargoClaseGateway {
    boolean acreditado(Integer anho, Integer mes);
}
