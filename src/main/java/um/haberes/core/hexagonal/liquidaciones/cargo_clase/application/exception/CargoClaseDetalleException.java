package um.haberes.core.hexagonal.liquidaciones.cargo_clase.application.exception;

public class CargoClaseDetalleException extends RuntimeException {
    private static final long serialVersionUID = -2654780766336048535L;
    public CargoClaseDetalleException(Long cargoClaseDetalleId) { super("Cannot find CargoClaseDetalleEntity " + cargoClaseDetalleId); }
}
