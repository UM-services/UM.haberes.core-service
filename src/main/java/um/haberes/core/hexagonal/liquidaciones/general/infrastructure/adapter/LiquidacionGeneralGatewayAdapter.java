package um.haberes.core.hexagonal.liquidaciones.general.infrastructure.adapter;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.general.domain.model.LiquidacionView;
import um.haberes.core.hexagonal.liquidaciones.general.domain.ports.out.LiquidacionGateway;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionByUniqueKeyUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionesByPeriodoUseCase;

@Component
@RequiredArgsConstructor
public class LiquidacionGeneralGatewayAdapter implements LiquidacionGateway {

    private final GetLiquidacionByUniqueKeyUseCase getLiquidacionByUniqueKeyUseCase;
    private final GetLiquidacionesByPeriodoUseCase getLiquidacionesByPeriodoUseCase;

    @Override
    public Optional<LiquidacionView> porClaveUnica(Long legajoId, Integer anho, Integer mes) {
        return getLiquidacionByUniqueKeyUseCase.getLiquidacionByUniqueKey(legajoId, anho, mes)
                .map(l -> new LiquidacionView(l.getLiquidacionId(), l.getLegajoId(), l.getAnho(), l.getMes(),
                        l.getBloqueado(), l.getEstado(), l.getLiquida(), l.getTotalRemunerativo(),
                        l.getTotalNoRemunerativo(), l.getTotalDeduccion(), l.getTotalNeto(),
                        l.getFechaLiquidacion(), l.getFechaAcreditacion(), l.getDependenciaId(), l.getSalida()));
    }

    @Override
    public List<LiquidacionView> porPeriodo(Integer anho, Integer mes) {
        return getLiquidacionesByPeriodoUseCase.getLiquidacionesByPeriodo(anho, mes).stream()
                .map(l -> new LiquidacionView(l.getLiquidacionId(), l.getLegajoId(), l.getAnho(), l.getMes(),
                        l.getBloqueado(), l.getEstado(), l.getLiquida(), l.getTotalRemunerativo(),
                        l.getTotalNoRemunerativo(), l.getTotalDeduccion(), l.getTotalNeto(),
                        l.getFechaLiquidacion(), l.getFechaAcreditacion(), l.getDependenciaId(), l.getSalida()))
                .toList();
    }
}
