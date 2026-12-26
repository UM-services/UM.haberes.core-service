package um.haberes.core.hexagonal.liquidaciones.novedad.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class NovedadUpload {
    private Long novedadUploadId;
    private Long legajoId;
    private int anho;
    private int mes;
    private Integer codigoId;
    private Integer dependenciaId;
    @Builder.Default
    private BigDecimal importe = BigDecimal.ZERO;
    @Builder.Default
    private String value = "";
    @Builder.Default
    private Byte pendiente = 0;
    private Object persona;
    private Object codigo;
    private Object dependencia;
    private LocalDateTime created;
    private LocalDateTime updated;

    public NovedadUpload(Long novedadUploadId, Long legajoId, int anho, int mes, Integer codigoId, Integer dependenciaId,
            BigDecimal importe, String value, Byte pendiente, Object persona, Object codigo, Object dependencia) {
        this.novedadUploadId = novedadUploadId;
        this.legajoId = legajoId;
        this.anho = anho;
        this.mes = mes;
        this.codigoId = codigoId;
        this.dependenciaId = dependenciaId;
        this.importe = importe;
        this.value = value;
        this.pendiente = pendiente;
        this.persona = persona;
        this.codigo = codigo;
        this.dependencia = dependencia;
    }
}
