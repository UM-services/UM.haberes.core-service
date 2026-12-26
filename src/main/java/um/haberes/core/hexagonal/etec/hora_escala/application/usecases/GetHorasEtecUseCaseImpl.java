package um.haberes.core.hexagonal.etec.hora_escala.application.usecases;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.etec.hora_escala.domain.model.AgrupadorHorasEtec;
import um.haberes.core.hexagonal.etec.hora_escala.domain.ports.in.GetHorasEtecUseCase;
import um.haberes.core.hexagonal.etec.hora_escala.domain.ports.out.CursosHorasEtecGateway;

@Component
@RequiredArgsConstructor
public class GetHorasEtecUseCaseImpl implements GetHorasEtecUseCase {

    private final CursosHorasEtecGateway cursosGateway;

    @Override
    public Map<Long, Map<Integer, BigDecimal>> porLegajoYSede(
            Long legajoId, Integer anho, Integer mes) {
        return AgrupadorHorasEtec.porLegajoYSede(
                cursosGateway.porLegajoYPeriodo(legajoId, anho, mes), legajoId);
    }
}
