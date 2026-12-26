package um.haberes.core.hexagonal.personas.persona.domain.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Contacto {
    private Long legajoId = null;
    @Builder.Default
    private String fijo = "";
    @Builder.Default
    private String movil = "";
    @Builder.Default
    private String mailPersonal = "";
    @Builder.Default
    private String mailInstitucional = "";
    private LocalDateTime created;
    private LocalDateTime updated;
}
