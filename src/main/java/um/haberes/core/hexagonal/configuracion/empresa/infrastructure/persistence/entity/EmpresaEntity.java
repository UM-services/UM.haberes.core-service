package um.haberes.core.hexagonal.configuracion.empresa.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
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
@Table(name = "empresa")
@Getter
@Setter
@EqualsAndHashCode(callSuper = false)
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class EmpresaEntity extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long empresaId = null;

    @Column(nullable = false, length = 200)
    private String razonSocial = "";

    @Column(nullable = false, length = 11, unique = true)
    private String cuit = "";

    @Column(nullable = false, length = 200)
    private String domicilio = "";

    @Column(length = 100)
    private String localidad = "";

    @Column(length = 255)
    private String logoPath = "";

    @Column(length = 255)
    private String certificadoPath = "";

    @Column(nullable = false)
    private Byte activo = 1;
}
