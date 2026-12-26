package um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class AntiguedadPeriodo {
    private Long antiguedadId;
    private Long legajoId;
    private Integer anho;
    private Integer mes;
    private Integer mesesDocentes;
    private Integer mesesAdministrativos;
    private Integer mesesEtec;
    private Long periodo;
    private LocalDateTime created;
    private LocalDateTime updated;
}
