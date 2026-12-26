package um.haberes.core.hexagonal.seguridad.domain.model;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder(toBuilder = true) @NoArgsConstructor @AllArgsConstructor
public class Usuario {
    private Long legajoId;
    @Builder.Default
    private String password = "";
    private OffsetDateTime lastLog;
    private Long build;
    private Long usuarioId;
    private Integer facultadId;
    @Builder.Default
    private Byte administrador = 0;
    private LocalDateTime created;
    private LocalDateTime updated;
}
