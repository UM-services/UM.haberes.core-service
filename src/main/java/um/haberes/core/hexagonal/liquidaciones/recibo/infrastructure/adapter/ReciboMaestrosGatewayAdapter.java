package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.ports.in.GetCodigoGrupoUseCase;
import um.haberes.core.hexagonal.liquidaciones.control.domain.ports.in.GetControlByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.CodigoGrupoView;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ControlPeriodoView;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ReciboMaestrosGateway;

@Component
@RequiredArgsConstructor
public class ReciboMaestrosGatewayAdapter implements ReciboMaestrosGateway {
    private final GetControlByPeriodoUseCase controlService;
    private final GetCodigoGrupoUseCase codigoGrupoService;

    @Override
    public ControlPeriodoView controlPeriodo(Integer anho, Integer mes) {
        var control = controlService.findByPeriodo(anho, mes);
        return new ControlPeriodoView(control.getFechaDesde(), control.getFechaHasta(),
                control.getFechaPago(), control.getFechaDeposito());
    }

    @Override
    public List<CodigoGrupoView> gruposCodigo() {
        return codigoGrupoService.findAll().stream()
                .map(grupo -> new CodigoGrupoView(grupo.getCodigoId(), grupo.getRemunerativo(),
                        grupo.getNoRemunerativo(), grupo.getDeduccion()))
                .toList();
    }
}
