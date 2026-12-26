package um.haberes.core.hexagonal.liquidaciones.individual.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record CargoLiquidacionView(Long cargoLiquidacionId, Long legajoId, Integer dependenciaId,
                                   String dependenciaAcronimo, OffsetDateTime fechaDesde,
                                   OffsetDateTime fechaHasta, Integer categoriaId,
                                   String categoriaNombre, BigDecimal categoriaBasico,
                                   BigDecimal estadoDocente, BigDecimal horasJornada, int jornada,
                                   int presentismo, String situacion, boolean docente) {
}
