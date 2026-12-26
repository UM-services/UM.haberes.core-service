package um.haberes.core.hexagonal.contabilidad.externos.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Comprobante {
    private Integer comprobanteId;
    @Builder.Default
    private String descripcion = "";
    private Integer tipoTransaccionId;
    @Builder.Default
    private Byte ordenPago = 0;
    @Builder.Default
    private Byte aplicaPendiente = 0;
    @Builder.Default
    private Byte cuentaCorriente = 0;
    @Builder.Default
    private Byte debita = 0;
    private long diasVigencia;
    @Builder.Default
    private Byte facturacionElectronica = 0;
    private Integer comprobanteAfipId;
    private Integer puntoVenta;
    private String letraComprobante;
}
