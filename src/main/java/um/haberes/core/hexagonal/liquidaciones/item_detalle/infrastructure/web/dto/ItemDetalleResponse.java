package um.haberes.core.hexagonal.liquidaciones.item_detalle.infrastructure.web.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ItemDetalleResponse {

    private Long itemDetalleId;
    private Long legajoId;
    private Integer anho;
    private Integer mes;
    private Integer codigoId;
    private BigDecimal cantidad;
    private String unidad;
    private BigDecimal baseCalculo;
    private BigDecimal porcentaje;
    private String origen;
    private Integer orden;
    private String observacion;
}
