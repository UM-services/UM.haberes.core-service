package um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out;

public interface ControlPeriodoReglasGateway {

    boolean existePeriodo(Integer anho, Integer mes);
}
