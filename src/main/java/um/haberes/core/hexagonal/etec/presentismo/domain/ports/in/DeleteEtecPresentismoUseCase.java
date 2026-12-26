package um.haberes.core.hexagonal.etec.presentismo.domain.ports.in;

public interface DeleteEtecPresentismoUseCase {

    void deleteEtecPresentismo(Long presentismoId);

    void deleteAllByAsignacionCargoId(Long asignacionCargoId);
}
