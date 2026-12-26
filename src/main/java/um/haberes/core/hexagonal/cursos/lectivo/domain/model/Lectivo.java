package um.haberes.core.hexagonal.cursos.lectivo.domain.model;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Lectivo {
    private Integer lectivoId;
    @Builder.Default
    private String nombre = "";
    private OffsetDateTime fechaInicio;
    private OffsetDateTime fechaFinal;
    private Integer reducido;
    private LocalDateTime created;
    private LocalDateTime updated;
}
