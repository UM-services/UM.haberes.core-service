package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CargoLiquidacionPeriodoView {
    private Long cargoLiquidacionId = null;
    private Long legajoId = null;
    private Integer anho = null;
    private Integer mes = null;
    private Integer dependenciaId = null;
    private OffsetDateTime fechaDesde = null;
    private OffsetDateTime fechaHasta = null;
    private Integer categoriaId = null;
    private String categoriaNombre = null;
    private BigDecimal categoriaBasico = null;
    private int jornada = 0;
    private int presentismo = 0;
    private BigDecimal asignacionEspecialPermanente = BigDecimal.ZERO;
    private String situacion = null;
    private Long periodo = null;
}
