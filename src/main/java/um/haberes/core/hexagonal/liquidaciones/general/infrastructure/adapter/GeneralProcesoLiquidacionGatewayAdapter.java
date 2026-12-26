package um.haberes.core.hexagonal.liquidaciones.general.infrastructure.adapter;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.general.domain.ports.out.ProcesoLiquidacionGateway;
import um.haberes.core.hexagonal.liquidaciones.proceso.domain.ports.in.EjecutarProcesoLiquidacionUseCase;

@Component
@RequiredArgsConstructor
public class GeneralProcesoLiquidacionGatewayAdapter implements ProcesoLiquidacionGateway {

    private final EjecutarProcesoLiquidacionUseCase ejecutarProcesoLiquidacionUseCase;

    @Override
    public void liquidar(Long legajoId, Integer anho, Integer mes, boolean forzar) {
        ejecutarProcesoLiquidacionUseCase.liquidar(legajoId, anho, mes, forzar);
    }

    @Override
    public void eliminarLiquidacion(Long legajoId, Integer anho, Integer mes, boolean forzar) {
        ejecutarProcesoLiquidacionUseCase.eliminarLiquidacion(legajoId, anho, mes, forzar);
    }

    @Override
    public void generarCargos(Long legajoId, Integer anho, Integer mes) {
        ejecutarProcesoLiquidacionUseCase.generarCargos(legajoId, anho, mes);
    }
}
