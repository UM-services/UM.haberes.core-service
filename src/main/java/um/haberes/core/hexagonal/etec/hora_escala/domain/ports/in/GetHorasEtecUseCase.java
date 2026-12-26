package um.haberes.core.hexagonal.etec.hora_escala.domain.ports.in;

import java.math.BigDecimal;
import java.util.Map;

public interface GetHorasEtecUseCase {

    Map<Long, Map<Integer, BigDecimal>> porLegajoYSede(Long legajoId, Integer anho, Integer mes);
}
