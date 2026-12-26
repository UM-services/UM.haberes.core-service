package um.haberes.core.hexagonal.etec.liquidacion.domain.ports.in;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import um.haberes.core.hexagonal.etec.liquidacion.domain.model.AcumuladorEtec;
import um.haberes.core.hexagonal.etec.liquidacion.domain.model.ControlEtecCalculo;

public interface EtecLiquidacionCalculatorUseCase {
    Map<Integer, BigDecimal> calcular(AcumuladorEtec acumulado, ControlEtecCalculo control);
    Map<Integer, BigDecimal> calcularYValidar(AcumuladorEtec acumulado, ControlEtecCalculo control,
            Set<Integer> codigosDisponibles);
    List<Integer> codigosEtec();
}
