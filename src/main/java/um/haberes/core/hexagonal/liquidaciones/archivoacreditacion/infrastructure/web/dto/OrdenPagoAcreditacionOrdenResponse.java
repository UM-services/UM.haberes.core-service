package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.dto;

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
public class OrdenPagoAcreditacionOrdenResponse {

    private boolean existe;

    private Long acreditacionPagoId;

    private Integer puntoVenta;

    private Long numeroComprobante;

    private BigDecimal totalSantander;

    private BigDecimal totalOtrosBancos;
}
