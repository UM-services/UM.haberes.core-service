package um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Contribución patronal configurada para un período. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ControlContribucion {

    private Long controlContribucionId;

    private Integer anho;

    private Integer mes;

    @Builder.Default
    private String codigo = "";

    @Builder.Default
    private String nombre = "";

    /** Base AFIP: 1, 5, 8 o 9. NULL/0 = importe fijo. */
    private Integer baseAfip;

    @Builder.Default
    private BigDecimal tasa = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal importeFijo = BigDecimal.ZERO;

    @Builder.Default
    private TipoContribucion tipo = TipoContribucion.LEGAL;

    @Builder.Default
    private RubroContribucion rubro = RubroContribucion.OTRO;

    @Builder.Default
    private Integer orden = 0;

    @Builder.Default
    private Byte activo = 1;

    @Builder.Default
    private String observacion = "";

    private LocalDateTime created;

    private LocalDateTime updated;
}
