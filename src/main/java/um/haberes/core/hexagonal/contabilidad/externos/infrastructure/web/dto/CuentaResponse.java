package um.haberes.core.hexagonal.contabilidad.externos.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CuentaResponse {
    private BigDecimal numeroCuenta;
    private String nombre;
    private Byte integradora;
    private int grado;
    private BigDecimal grado1;
    private BigDecimal grado2;
    private BigDecimal grado3;
    private BigDecimal grado4;
    private Integer geograficaId;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime fechaBloqueo;
    private Byte visible;
    private Long cuentaContableId;
}
