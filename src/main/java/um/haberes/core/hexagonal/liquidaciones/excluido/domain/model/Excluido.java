package um.haberes.core.hexagonal.liquidaciones.excluido.domain.model;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Excluido {
    private Long excluidoId;
    private Long legajoId;
    @Builder.Default
    private int anho = 0;
    @Builder.Default
    private int mes = 0;
    private OffsetDateTime fecha;
    @Builder.Default
    private String observaciones = "";
    private LocalDateTime created;
    private LocalDateTime updated;
}
