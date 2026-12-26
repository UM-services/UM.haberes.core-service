package um.haberes.core.hexagonal.liquidaciones.sijp.infrastructure.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GetNovedadViewsUseCase;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.model.NovedadFiscalView;
import um.haberes.core.hexagonal.liquidaciones.sijp.domain.ports.out.NovedadGateway;

@Component
@RequiredArgsConstructor
public class SijpNovedadGatewayAdapter implements NovedadGateway {

    private final GetNovedadViewsUseCase getNovedadViewsUseCase;

    @Override
    public List<NovedadFiscalView> porCodigo(Integer codigoId, Integer anho, Integer mes) {
        return getNovedadViewsUseCase.porCodigo(codigoId, anho, mes).stream()
                .map(n -> new NovedadFiscalView(n.legajoId(), n.dependenciaId(), n.importe()))
                .toList();
    }
}
