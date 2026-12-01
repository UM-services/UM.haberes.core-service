package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.persistence.entity;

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
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.EstadoAsientoSueldosJob;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.domain.model.EtapaAsientoSueldosJob;
import um.haberes.core.model.AuditableEntity;

/** Job de generación de imputaciones individuales de un período. */
@Entity
@DynamicUpdate
@Table(name = "contable_asiento_sueldos_job")
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AsientoSueldosJobEntity extends AuditableEntity {

    @Id
    @Column(name = "job_id", length = 36)
    private String jobId;

    @Enumerated(EnumType.STRING)
    @Column(length = 16, nullable = false)
    private EstadoAsientoSueldosJob estado;

    @Enumerated(EnumType.STRING)
    @Column(length = 32)
    private EtapaAsientoSueldosJob etapa;

    @Column(nullable = false)
    private int anho;

    @Column(nullable = false)
    private int mes;

    @Column(name = "total_legajos", nullable = false)
    private int totalLegajos;

    @Column(nullable = false)
    private int procesados;

    @Lob
    @Column(name = "errores_json")
    private String erroresJson;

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
