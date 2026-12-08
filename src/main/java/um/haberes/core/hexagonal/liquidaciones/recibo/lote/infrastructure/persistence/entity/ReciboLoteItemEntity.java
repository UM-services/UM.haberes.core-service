package um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.persistence.entity;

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
@Table(name = "recibo_lote_item",
        uniqueConstraints = @UniqueConstraint(columnNames = {"jobId", "legajoId"}))
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ReciboLoteItemEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reciboLoteItemId = null;

    @Column(nullable = false, length = 36)
    private String jobId = "";

    @Column(nullable = false)
    private Long legajoId = null;

    private Long reciboId;

    @Column(nullable = false, length = 16)
    private String estado = "PENDIENTE";

    @Column(length = 500)
    private String error = "";
}
