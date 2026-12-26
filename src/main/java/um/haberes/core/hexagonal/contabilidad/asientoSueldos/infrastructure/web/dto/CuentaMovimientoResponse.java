package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@EqualsAndHashCode
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CuentaMovimientoResponse {
    private Long cuentaMovimientoId = null;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime fechaContable = null;
    private int ordenContable = 0;
    private int item = 0;
    private BigDecimal numeroCuenta = null;
    private Byte debita = 0;
    private Integer comprobanteId = null;
    private String concepto = "";
    private BigDecimal importe = BigDecimal.ZERO;
    private Integer proveedorId = null;
    private int numeroAnulado = 0;
    private int version = 0;
    private Long proveedorMovimientoId = null;
    private Long proveedorMovimientoIdOrdenPago = null;
    private Byte apertura = 0;
    private Long trackId = null;
    private um.haberes.core.hexagonal.contabilidad.externos.domain.model.Cuenta cuentaDto = null;

    public static CuentaMovimientoResponse from(
            um.haberes.core.hexagonal.contabilidad.externos.domain.model.CuentaMovimiento m) {
        if (m == null) return null;
        return new CuentaMovimientoResponse(
                m.getCuentaMovimientoId(), m.getFechaContable(), m.getOrdenContable(), m.getItem(),
                m.getNumeroCuenta(), m.getDebita(), m.getComprobanteId(), m.getConcepto(), m.getImporte(),
                m.getProveedorId(), m.getNumeroAnulado(), m.getVersion(), m.getProveedorMovimientoId(),
                m.getProveedorMovimientoIdOrdenPago(), m.getApertura(), m.getTrackId(), m.getCuentaDto());
    }
}
