package um.haberes.core.hexagonal.liquidaciones.situacion.domain.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Situacion {
    private Integer situacionId;
    @Builder.Default
    private String nombre = "";
    @Builder.Default
    private Byte interino = 0;
    @Builder.Default
    private Byte ordinario = 0;
    @Builder.Default
    private Byte planta = 0;
    @Builder.Default
    private Byte contratado = 0;
    @Builder.Default
    private Byte secundario = 0;
    private LocalDateTime created;
    private LocalDateTime updated;
}
