package um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out;

public interface CargosActivosReglasGateway {

    boolean tieneCargosActivos(Long legajoId, Integer anho, Integer mes);
}
