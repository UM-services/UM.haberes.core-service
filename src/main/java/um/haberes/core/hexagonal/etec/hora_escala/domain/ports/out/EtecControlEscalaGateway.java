package um.haberes.core.hexagonal.etec.hora_escala.domain.ports.out;

import java.util.Optional;

public interface EtecControlEscalaGateway {

    Optional<Long> controlEtecIdPorPeriodo(Integer anho, Integer mes);
}
