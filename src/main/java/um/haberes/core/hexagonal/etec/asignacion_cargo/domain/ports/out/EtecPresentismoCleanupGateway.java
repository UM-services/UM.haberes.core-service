package um.haberes.core.hexagonal.etec.asignacion_cargo.domain.ports.out;

public interface EtecPresentismoCleanupGateway {

    void deleteAllByAsignacionCargoId(Long asignacionCargoId);
}
