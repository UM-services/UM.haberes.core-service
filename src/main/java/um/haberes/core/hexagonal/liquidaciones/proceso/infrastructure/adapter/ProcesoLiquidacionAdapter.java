package um.haberes.core.hexagonal.liquidaciones.proceso.infrastructure.adapter;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.proceso.domain.ports.in.EjecutarLiquidacionLegacyUseCase;
import um.haberes.core.hexagonal.liquidaciones.proceso.domain.ports.in.EjecutarProcesoLiquidacionUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GenerarCargosLegajoUseCase;

@Component
@RequiredArgsConstructor
public class ProcesoLiquidacionAdapter implements EjecutarProcesoLiquidacionUseCase {
    private final EjecutarLiquidacionLegacyUseCase liquidacionLegacy;
    private final GenerarCargosLegajoUseCase generarCargosLegajoUseCase;

    @Override
    public void liquidar(Long legajoId, Integer anho, Integer mes, boolean forzar) {
        liquidacionLegacy.liquidacionByLegajoId(legajoId, anho, mes, forzar);
    }

    @Override
    public void eliminarLiquidacion(Long legajoId, Integer anho, Integer mes, boolean forzar) {
        liquidacionLegacy.deleteLiquidacionByLegajoId(legajoId, anho, mes, forzar);
    }

    @Override
    public void generarCargos(Long legajoId, Integer anho, Integer mes) {
        generarCargosLegajoUseCase.generar(legajoId, anho, mes);
    }
}
