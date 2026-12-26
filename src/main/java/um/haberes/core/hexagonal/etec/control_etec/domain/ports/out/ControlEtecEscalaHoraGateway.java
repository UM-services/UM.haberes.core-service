package um.haberes.core.hexagonal.etec.control_etec.domain.ports.out;

public interface ControlEtecEscalaHoraGateway {

    void copiarEscalaHora(Long controlOrigenId, Long controlDestinoId);
}
