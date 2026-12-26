package um.haberes.core.hexagonal.contabilidad.externos.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Cuenta {
    private BigDecimal numeroCuenta;
    @Builder.Default
    private String nombre = "";
    @Builder.Default
    private Byte integradora = 0;
    @Builder.Default
    private int grado = 0;
    private BigDecimal grado1;
    private BigDecimal grado2;
    private BigDecimal grado3;
    private BigDecimal grado4;
    private Integer geograficaId;
    private OffsetDateTime fechaBloqueo;
    @Builder.Default
    private Byte visible = 0;
    private Long cuentaContableId;
}
