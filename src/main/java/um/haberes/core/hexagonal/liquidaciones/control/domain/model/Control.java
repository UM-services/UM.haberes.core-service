package um.haberes.core.hexagonal.liquidaciones.control.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Control {
    @Builder.Default
    private Long controlId = null;
    @Builder.Default
    private Integer anho = null;
    @Builder.Default
    private Integer mes = null;
    @Builder.Default
    private OffsetDateTime fechaDesde = null;
    @Builder.Default
    private OffsetDateTime fechaHasta = null;
    @Builder.Default
    private OffsetDateTime fechaPago = null;
    @Builder.Default
    private String aporteJubilatorio = null;
    @Builder.Default
    private String depositoBanco = null;
    @Builder.Default
    private OffsetDateTime fechaDeposito = null;
    @Builder.Default
    private BigDecimal doctorado = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal maestria = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal especializacion = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal familiaNumerosa = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal escuelaPrimaria = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal escuelaSecundaria = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal escuelaPrimariaNumerosa = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal escuelaSecundariaNumerosa = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal prenatal = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal libre = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal ayudaEscolar = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal matrimonio = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal nacimiento = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal funcionDireccion = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal mayorResponsabilidadPatrimonial = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal polimedb = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal polimedo = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal montoeci = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal valampo = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal jubilaem = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal inssjpem = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal osociaem = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal jubilpat = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal inssjpat = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal osocipat = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal ansalpat = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal salfapat = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal minimoAporte = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal maximoAporte = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal mincontr = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal maximo1sijp = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal maximo2sijp = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal maximo3sijp = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal maximo4sijp = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal maximo5sijp = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal estadoDocenteTitular = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal estadoDocenteAdjunto = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal estadoDocenteAuxiliar = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal adicionalHoraCargoClase = BigDecimal.ZERO;
    @Builder.Default
    private Integer modoLiquidacionId = null;
    @Builder.Default
    private ModoLiquidacionControl modoLiquidacion = null;
    private LocalDateTime created;
    private LocalDateTime updated;

    @Deprecated
    public BigDecimal getHoraReferenciaEtec() {
        return BigDecimal.ZERO;
    }
}
