package um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Traza de cálculo de un item para el recibo: cantidad, unidad, base y tasa. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemDetalle {

    private Long itemDetalleId;

    private Long legajoId;

    private Integer anho;

    private Integer mes;

    private Integer codigoId;

    @Builder.Default
    private BigDecimal cantidad = BigDecimal.ONE;

    @Builder.Default
    private String unidad = "U";

    @Builder.Default
    private BigDecimal baseCalculo = BigDecimal.ZERO;

    private BigDecimal porcentaje;

    @Builder.Default
    private String origen = "ITEM";

    @Builder.Default
    private Integer orden = 0;

    @Builder.Default
    private String observacion = "";

    private LocalDateTime created;

    private LocalDateTime updated;
}
