package um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.persistence.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import um.haberes.core.model.AuditableEntity;

@Entity
@Table(name = "recibo_lote_job")
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ReciboLoteJobEntity extends AuditableEntity {

    @Id
    @Column(length = 36)
    private String jobId = "";

    @Column(nullable = false)
    private Integer anho = 0;

    @Column(nullable = false)
    private Integer mes = 0;

    @Column(nullable = false, length = 10)
    private String tipo = "MENSUAL";

    @Column(nullable = false, length = 20)
    private String estado = "PENDIENTE";

    @Column(nullable = false)
    private Integer total = 0;

    @Column(nullable = false)
    private Integer procesados = 0;

    @Column(nullable = false)
    private Integer emitidos = 0;

    @Column(nullable = false)
    private Integer errores = 0;

    @Column(columnDefinition = "LONGTEXT")
    private String erroresJson;

    private Long usuarioId;

    private LocalDateTime heartbeat;

    private LocalDateTime iniciado;

    private LocalDateTime finalizado;
}
