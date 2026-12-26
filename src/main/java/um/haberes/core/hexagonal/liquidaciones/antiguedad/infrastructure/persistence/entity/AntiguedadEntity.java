package um.haberes.core.hexagonal.liquidaciones.antiguedad.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import um.haberes.core.model.AuditableEntity;

@Entity
@Table(name = "antiguedad", uniqueConstraints = {@UniqueConstraint(columnNames = {"legajoId", "anho", "mes"})})
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString @NoArgsConstructor @AllArgsConstructor
public class AntiguedadEntity extends AuditableEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long antiguedadId = null;
    private Long legajoId = null;
    private int anho = 0;
    private int mes = 0;
    private int mesesDocentes = 0;
    private int mesesAdministrativos = 0;
    private int mesesEtec = 0;
}
