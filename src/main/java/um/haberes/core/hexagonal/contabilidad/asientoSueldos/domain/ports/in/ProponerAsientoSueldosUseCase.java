package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.ports.in;

import java.math.BigDecimal;
import java.util.List;

import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosLinea;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.AsientoSueldosPropuesta;

/** Calcula, sin persistir, el asiento de sueldos de un período. */
public interface ProponerAsientoSueldosUseCase {

    AsientoSueldosPropuesta proponer(Integer anho, Integer mes, BigDecimal sueldosAjustado,
            List<AsientoSueldosLinea> lineasManuales);
}
