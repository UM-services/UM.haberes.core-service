package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.adapter;

import java.util.List;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.NovedadAcreditacionView;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.NovedadAcreditacionGateway;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GetNovedadesByCodigoUseCase;

@Component
@RequiredArgsConstructor
public class NovedadAcreditacionGatewayAdapter implements NovedadAcreditacionGateway {

    private final GetNovedadesByCodigoUseCase getNovedadesByCodigoUseCase;

    @Override
    public List<NovedadAcreditacionView> porCodigo(Integer codigoId, Integer anho, Integer mes) {
        return getNovedadesByCodigoUseCase.getNovedadesByCodigo(codigoId, anho, mes).stream()
                .map(novedad -> new NovedadAcreditacionView(novedad.getLegajoId(), novedad.getImporte()))
                .toList();
    }
}
