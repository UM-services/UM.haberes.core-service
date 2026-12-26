package um.haberes.core.hexagonal.seguridad.infrastructure.persistence.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import um.haberes.core.model.AuditableEntity;

@Entity
@Table(name = "usuario")
@Getter @Setter @EqualsAndHashCode(callSuper = false) @ToString
@NoArgsConstructor @AllArgsConstructor @Builder(toBuilder = true)
public class UsuarioEntity extends AuditableEntity {
    @Id
    private Long legajoId;
    @Builder.Default
    private String password = "";
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime lastLog;
    private Long build;
    private Long usuarioId;
    private Integer facultadId;
    @Builder.Default
    private Byte administrador = 0;
}
