package um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Antiguedad {
    private Long antiguedadId;
    @Builder.Default
    private Long legajoId = null;
    @Builder.Default
    private int anho = 0;
    @Builder.Default
    private int mes = 0;
    @Builder.Default
    private int mesesDocentes = 0;
    @Builder.Default
    private int mesesAdministrativos = 0;
    @Builder.Default
    private int mesesEtec = 0;
    private PersonaAntiguedad persona;
    private LocalDateTime created;
    private LocalDateTime updated;
}
