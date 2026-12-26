package um.haberes.core.hexagonal.liquidaciones.individual.infrastructure.adapter;

import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.LiquidacionView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.LiquidacionGateway;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionByUniqueKeyUseCase;

@Component
@RequiredArgsConstructor
public class LiquidacionIndividualGatewayAdapter implements LiquidacionGateway {

    private final GetLiquidacionByUniqueKeyUseCase getLiquidacionByUniqueKeyUseCase;

    @Override
    public Optional<LiquidacionView> porClaveUnica(Long legajoId, Integer anho, Integer mes) {
        return getLiquidacionByUniqueKeyUseCase.getLiquidacionByUniqueKey(legajoId, anho, mes)
                .map(l -> new LiquidacionView(l.getLiquidacionId(), l.getLegajoId(), l.getAnho(), l.getMes(),
                        l.getBloqueado(), l.getEstado(), l.getLiquida(), l.getTotalRemunerativo(),
                        l.getTotalNoRemunerativo(), l.getTotalDeduccion(), l.getTotalNeto(),
                        l.getFechaLiquidacion(), l.getFechaAcreditacion(), l.getDependenciaId(), l.getSalida()));
    }
}
