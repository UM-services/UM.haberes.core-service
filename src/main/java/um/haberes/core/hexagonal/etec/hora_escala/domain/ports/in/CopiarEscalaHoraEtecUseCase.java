package um.haberes.core.hexagonal.etec.hora_escala.domain.ports.in;

public interface CopiarEscalaHoraEtecUseCase {

    void copiar(Long controlOrigenId, Long controlDestinoId);
}
