package um.haberes.core.hexagonal.liquidaciones.recibo.infrastructure.persistence.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import um.haberes.core.model.AuditableEntity;

@Entity
@Table(name = "recibo", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"numero"}),
        @UniqueConstraint(columnNames = {"codigoVerificacion"}),
        @UniqueConstraint(columnNames = {"anho", "mes", "tipo", "secuencia"})
})
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ReciboEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reciboId = null;

    @Column(nullable = false, length = 30)
    private String numero = "";

    @Column(nullable = false)
    private Integer secuencia = 0;

    @Column(nullable = false)
    private Long legajoId = null;

    @Column(nullable = false)
    private Integer anho = 0;

    @Column(nullable = false)
    private Integer mes = 0;

    @Column(nullable = false, length = 10)
    private String tipo = "MENSUAL";

    @Column(nullable = false, length = 15)
    private String estado = "EMITIDO";

    @Column(nullable = false)
    private OffsetDateTime fechaEmision = null;

    @Column(nullable = false, length = 64)
    private String hashContenido = "";

    @Column(nullable = false, length = 32)
    private String codigoVerificacion = "";

    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String contenidoJson = "";

    @Column(nullable = false, precision = 16, scale = 2)
    private BigDecimal totalRemunerativo = BigDecimal.ZERO;

    @Column(nullable = false, precision = 16, scale = 2)
    private BigDecimal totalNoRemunerativo = BigDecimal.ZERO;

    @Column(nullable = false, precision = 16, scale = 2)
    private BigDecimal totalDeduccion = BigDecimal.ZERO;

    @Column(nullable = false, precision = 16, scale = 2)
    private BigDecimal totalNeto = BigDecimal.ZERO;

    @Column(nullable = false, precision = 16, scale = 2)
    private BigDecimal totalContribuciones = BigDecimal.ZERO;
}
