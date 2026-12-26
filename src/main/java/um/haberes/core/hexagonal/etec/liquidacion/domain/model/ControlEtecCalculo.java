package um.haberes.core.hexagonal.etec.liquidacion.domain.model;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Parámetros del control ETEC requeridos por el cálculo de los conceptos 984 a 990.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ControlEtecCalculo {

    private BigDecimal horasReferenciaCargo;

    private BigDecimal garantia;

    private BigDecimal horasAdicionalCargaHoraria;

    private BigDecimal valorHoraAdicionalCargaHoraria;
}
