package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.persistence.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.DynamicUpdate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.BancoArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.EstadoArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.EtapaArchivoAcreditacionJob;
import um.haberes.core.model.AuditableEntity;

/** Cabecera del job de generación del archivo de acreditación. */
@Entity
@DynamicUpdate
@Table(name = "acreditacion_archivo_job")
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArchivoAcreditacionJobEntity extends AuditableEntity {

    @Id
    @Column(name = "job_id", length = 36)
    private String jobId;

    @Enumerated(EnumType.STRING)
    @Column(name = "banco", length = 16, nullable = false)
    private BancoArchivoAcreditacion banco;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", length = 16, nullable = false)
    private EstadoArchivoAcreditacionJob estado;

    @Enumerated(EnumType.STRING)
    @Column(name = "etapa", length = 32)
    private EtapaArchivoAcreditacionJob etapa;

    @Column(nullable = false)
    private int anho;

    @Column(nullable = false)
    private int mes;

    @Column(name = "fecha_pago", nullable = false)
    private LocalDateTime fechaPago;

    @Column(name = "num_envio", nullable = false)
    private int numEnvio;

    @Column(length = 1, nullable = false)
    private String salida;

    @Column(name = "dependencia_id", nullable = false)
    private int dependenciaId;

    @Column(name = "codigo_id", nullable = false)
    private int codigoId;

    @Column(nullable = false)
    private boolean cci;

    @Column(nullable = false)
    private boolean completo;

    @Column(name = "total_legajos", nullable = false)
    private int totalLegajos;

    @Column(nullable = false)
    private int procesados;

    private Integer cantidad;

    @Column(precision = 18, scale = 2)
    private BigDecimal total;

    @Column(name = "nombre_archivo", length = 120)
    private String nombreArchivo;

    @Column(name = "hash_sha256", length = 64)
    private String hashSha256;

    @Lob
    @Column(name = "rechazos_json")
    private String rechazosJson;

    @Column(length = 500)
    private String mensaje;

    @Column(nullable = false)
    private int intentos;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(name = "usuario_login", length = 50)
    private String usuarioLogin;

    private LocalDateTime heartbeat;

    private LocalDateTime iniciado;

    private LocalDateTime finalizado;
}
