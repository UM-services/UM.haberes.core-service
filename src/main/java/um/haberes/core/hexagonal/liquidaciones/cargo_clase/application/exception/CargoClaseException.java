package um.haberes.core.hexagonal.liquidaciones.cargo_clase.application.exception;

public class CargoClaseException extends RuntimeException {
    private static final long serialVersionUID = 5929880875063849507L;
    public CargoClaseException(Long cargoclaseId) { super("Cannot find CargoClaseEntity " + cargoclaseId); }
}
