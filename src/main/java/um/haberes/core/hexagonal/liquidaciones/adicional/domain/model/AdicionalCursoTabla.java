package um.haberes.core.hexagonal.liquidaciones.adicional.domain.model;

import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class AdicionalCursoTabla {
    private Long adicionalCursoTablaId;
    private long periodoDesde = 0L;
    private long periodoHasta = 0L;
    private Integer facultadId;
    private Integer geograficaId;
    private FacultadAdicionalCurso facultad;
    private GeograficaAdicionalCurso geografica;
    private List<AdicionalCursoRango> adicionalCursoRangos;
    private LocalDateTime created;
    private LocalDateTime updated;
}
