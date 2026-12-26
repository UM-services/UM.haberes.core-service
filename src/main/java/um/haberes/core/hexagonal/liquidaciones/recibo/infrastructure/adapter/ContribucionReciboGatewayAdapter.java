package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.in.ContribucionCalculoUseCase;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ContribucionLineaRecibo;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ContribucionLegajoRecibo;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ContribucionReciboGateway;

@Component
@RequiredArgsConstructor
public class ContribucionReciboGatewayAdapter implements ContribucionReciboGateway {

    private final ContribucionCalculoUseCase contribucionCalculoUseCase;

    @Override
    public Optional<ContribucionLegajoRecibo> calcularLegajo(Integer anho, Integer mes, Long legajoId) {
        return contribucionCalculoUseCase.calcular(anho, mes, List.of(legajoId)).stream()
                .findFirst()
                .map(contribucion -> new ContribucionLegajoRecibo(contribucion.total(),
                        contribucion.lineas().stream()
                                .map(linea -> new ContribucionLineaRecibo(linea.codigo(),
                                        linea.nombre(), linea.base(), linea.tasa(), linea.importe(),
                                        linea.rubro() == null ? null : linea.rubro().name()))
                                .toList()));
    }
}
