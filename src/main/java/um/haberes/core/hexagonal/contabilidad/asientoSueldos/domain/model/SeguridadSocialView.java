package um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model;

import java.math.BigDecimal;

public record SeguridadSocialView(BigDecimal totalAportes, BigDecimal totalLeyesSociales) {
}
