package um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out;

import java.util.Optional;

import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ContribucionLegajoRecibo;

public interface ContribucionReciboGateway {

    Optional<ContribucionLegajoRecibo> calcularLegajo(Integer anho, Integer mes, Long legajoId);
}
