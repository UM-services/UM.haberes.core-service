package um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import um.haberes.core.model.AuditableEntity;

@Entity
@Table(name = "novedad_upload")
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString @NoArgsConstructor @AllArgsConstructor
public class NovedadUploadEntity extends AuditableEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long novedadUploadId = null;
    private Long legajoId = null;
    private int anho = 0;
    private int mes = 0;
    private Integer codigoId = null;
    private Integer dependenciaId = null;
    private BigDecimal importe = BigDecimal.ZERO;
    @Column(name = "`value`")
    private String value = "";
    private Byte pendiente = 0;
    @OneToOne(optional = true)
    @JoinColumn(name = "legajoId", insertable = false, updatable = false)
    private um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.entity.PersonaEntity persona = null;
    @OneToOne(optional = true)
    @JoinColumn(name = "codigoId", insertable = false, updatable = false)
    private um.haberes.core.hexagonal.liquidaciones.codigo.infrastructure.persistence.entity.CodigoEntity codigo = null;
    @OneToOne(optional = true)
    @JoinColumn(name = "dependenciaId", insertable = false, updatable = false)
    private um.haberes.core.hexagonal.personas.dependencia.infrastructure.persistence.entity.DependenciaEntity dependencia = null;
}
