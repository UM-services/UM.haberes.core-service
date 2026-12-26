package um.haberes.core.hexagonal.etec.presentismo_horas.domain.ports.out;

import java.math.BigDecimal;
import java.util.Map;

public interface EtecHorasPresentismoGateway {

    Map<Integer, BigDecimal> horasPorSede(Long legajoId, Integer anho, Integer mes);
}
