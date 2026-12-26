package um.haberes.core.hexagonal.etec.presentismo_horas.infrastructure.adapter;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.etec.hora_escala.domain.ports.in.GetHorasEtecUseCase;
import um.haberes.core.hexagonal.etec.presentismo_horas.domain.ports.out.EtecHorasPresentismoGateway;

@Component
@RequiredArgsConstructor
public class EtecHorasPresentismoGatewayAdapter implements EtecHorasPresentismoGateway {

    private final GetHorasEtecUseCase getHorasEtecUseCase;

    @Override
    public Map<Integer, BigDecimal> horasPorSede(Long legajoId, Integer anho, Integer mes) {
        return getHorasEtecUseCase.porLegajoYSede(legajoId, anho, mes)
                .getOrDefault(legajoId, Map.of());
    }
}
