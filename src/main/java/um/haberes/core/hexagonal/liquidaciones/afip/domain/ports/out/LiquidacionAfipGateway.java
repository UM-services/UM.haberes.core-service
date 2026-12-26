package um.haberes.core.hexagonal.liquidaciones.afip.domain.ports.out;

import java.util.List;

import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.LiquidacionFiscalView;

public interface LiquidacionAfipGateway {
    List<LiquidacionFiscalView> porPeriodoFiscal(Integer anho, Integer mes);
}
