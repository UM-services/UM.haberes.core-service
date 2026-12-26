package um.haberes.core.hexagonal.liquidaciones.actividad.domain.model;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class ActividadPeriodo {
    private Long actividadId;
    private Long legajoId;
    private Integer anho;
    private Integer mes;
    private Byte docente;
    private Byte otras;
    private Byte clases;
    private Integer dependenciaId;
    private Long periodo;
    private LocalDateTime created;
    private LocalDateTime updated;
}
