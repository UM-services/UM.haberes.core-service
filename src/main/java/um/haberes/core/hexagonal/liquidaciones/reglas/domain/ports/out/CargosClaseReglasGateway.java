package um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out;

public interface CargosClaseReglasGateway {

    boolean tieneCargosConClase(Long legajoId, Integer anho, Integer mes);
}
