package um.haberes.core.hexagonal.liquidaciones.antiguedad.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.Immutable;
import um.haberes.core.model.AuditableEntity;

@Entity
@Table(name = "vw_antiguedad_periodo")
@Immutable
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString @NoArgsConstructor @AllArgsConstructor
public class AntiguedadPeriodoEntity extends AuditableEntity {
    @Id
    private Long antiguedadId = null;
    private Long legajoId = null;
    private Integer anho = null;
    private Integer mes = null;
    private Integer mesesDocentes = null;
    private Integer mesesAdministrativos = null;
    private Integer mesesEtec = null;
    private Long periodo = null;
}
