package um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.Immutable;
import um.haberes.core.model.AuditableEntity;

@Entity
@Table(name = "vw_persona_search")
@Immutable
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString @NoArgsConstructor @AllArgsConstructor
public class PersonaSearchEntity extends AuditableEntity {
    @Id
    private Long legajoId = null;
    private BigDecimal documento = BigDecimal.ZERO;
    private String apellido = "";
    private String nombre = "";
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime nacimiento = null;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime altaDocente = null;
    private int ajusteDocente = 0;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime altaAdministrativa = null;
    private int ajusteAdministrativo = 0;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime altaEtec = null;
    private String estadoCivil = "";
    private Integer situacionId = null;
    private Byte reemplazoDesarraigo = 0;
    private Byte mitadDesarraigo = 0;
    private String cuil = "";
    private int posgrado = 0;
    private int estado = 1;
    private String liquida = "S";
    private int estadoAfip = 1;
    private Integer dependenciaId = null;
    private String salida = null;
    private Long obraSocial = null;
    private Integer actividadAfip = null;
    private Integer localidadAfip = null;
    private Integer situacionAfip = null;
    private Integer modeloContratacionAfip = null;
    private String search = null;
}
