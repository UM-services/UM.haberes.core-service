package um.haberes.core.hexagonal.liquidaciones.afip.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Registro SICORE de retención o devolución de ganancias.
 *
 * <p>
 * Replica los campos variables de {@code bonos.vb6/clsTXTRetencion.cls}. Los campos fijos del
 * layout (impuesto 787, régimen 160, operación 1, condición 1, tipo de documento 86) se
 * renderizan en {@link um.haberes.core.hexagonal.liquidaciones.afip.domain.model.layout.SicoreLayout}.
 * </p>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistroRetencion {

    /** 7 = retención, 8 = devolución. */
    @Builder.Default
    private int comprobante = 0;

    private LocalDate fechaEmisionComp;

    @Builder.Default
    private BigDecimal baseCalculo = BigDecimal.ZERO;

    private LocalDate fechaEmisionRet;

    @Builder.Default
    private BigDecimal importeRetencion = BigDecimal.ZERO;

    @Builder.Default
    private BigDecimal porcentajeExclusion = BigDecimal.ZERO;

    @Builder.Default
    private String numeroDocumento = "";
}
