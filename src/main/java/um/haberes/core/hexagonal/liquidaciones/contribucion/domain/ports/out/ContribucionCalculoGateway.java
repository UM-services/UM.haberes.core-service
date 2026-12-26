package um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.out;

import java.math.BigDecimal;
import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.LiquidacionContribucion;

public interface ContribucionCalculoGateway {

    boolean existeControl(Integer anho, Integer mes);

    List<AfipContexto> contextos(Integer anho, Integer mes, List<LiquidacionContribucion> liquidaciones);

    /** Total F931 del período, o {@code null} si no existe declaración. */
    BigDecimal totalF931(Integer anho, Integer mes);

    record AfipContexto(String cuil, BigDecimal baseImponible1, BigDecimal baseImponible4,
                        BigDecimal baseImponible5, BigDecimal baseImponible8, BigDecimal baseImponible9,
                        BigDecimal baseImponible10) {
    }
}
