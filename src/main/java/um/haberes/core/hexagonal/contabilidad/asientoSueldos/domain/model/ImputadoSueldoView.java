package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.math.BigDecimal;

public record ImputadoSueldoView(BigDecimal cuentaSueldos, BigDecimal totalImputado) {
}
