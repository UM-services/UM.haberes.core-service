package um.haberes.core.hexagonal.contabilidad.externos.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class ProveedorMovimiento {
    private Long proveedorMovimientoId;
    private Integer proveedorId;
    @Builder.Default
    private String nombreBeneficiario = "";
    private Integer comprobanteId;
    private OffsetDateTime fechaComprobante;
    private OffsetDateTime fechaVencimiento;
    private int prefijo;
    private long numeroComprobante;
    @Builder.Default
    private BigDecimal netoSinDescuento = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal descuento = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal neto = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal importe = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal cancelado = BigDecimal.ZERO;
    private OffsetDateTime fechaContable;
    private Integer ordenContable;
    private String concepto;
    private OffsetDateTime fechaAnulacion;
    @Builder.Default
    private Byte conCargo = 0;
    @Builder.Default
    private Byte solicitaFactura = 0;
    private Integer geograficaId;
    private Comprobante comprobante;
}
