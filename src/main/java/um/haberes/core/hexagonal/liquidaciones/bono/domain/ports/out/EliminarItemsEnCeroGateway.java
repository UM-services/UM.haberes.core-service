package um.haberes.core.hexagonal.liquidaciones.bono.domain.ports.out;

public interface EliminarItemsEnCeroGateway {
    void eliminarItemsEnCero(Long legajoId, Integer anho, Integer mes);
}
