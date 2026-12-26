package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.service;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.exception.CargoLiquidacionException;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.LiquidacionGeneracionGuardGateway;

@Component
@RequiredArgsConstructor
public class GeneracionCargosGuard {
    private final LiquidacionGeneracionGuardGateway liquidacionGateway;

    public void validarLegajo(Long legajoId, Integer anho, Integer mes) {
        if (liquidacionGateway.legajoAcreditado(legajoId, anho, mes)) {
            throw new CargoLiquidacionException("El período " + anho + "/" + mes
                    + " ya está acreditado para el legajo " + legajoId
                    + "; no se pueden generar cargos");
        }
    }
    public void validarPeriodo(Integer anho, Integer mes) {
        if (liquidacionGateway.hayAcreditadasEnPeriodo(anho, mes)) {
            throw new CargoLiquidacionException("El período " + anho + "/" + mes
                    + " ya tiene liquidaciones acreditadas; no se pueden generar cargos");
        }
    }
}
