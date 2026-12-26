package um.haberes.core.hexagonal.cursos.curso_cargo_novedad.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import um.haberes.core.util.Jsonifyable;

@Getter
@Setter
@Builder
@EqualsAndHashCode
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CursoCargoNovedad implements Jsonifyable {
    private Long cursoCargoNovedadId = null;
    private Long cursoId = null;
    private int anho = 0;
    private int mes = 0;
    private Integer cargoTipoId = null;
    private Long legajoId = null;
    @Builder.Default
    private BigDecimal horasSemanales = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal horasTotales = BigDecimal.ZERO;
    @Builder.Default
    private Byte desarraigo = 0;
    @Builder.Default
    private Byte alta = 0;
    @Builder.Default
    private Byte baja = 0;
    @Builder.Default
    private Byte cambio = 0;
    private String solicitud = null;
    @Builder.Default
    private Byte autorizado = 0;
    @Builder.Default
    private Byte rechazado = 0;
    private String respuesta = null;
    @Builder.Default
    private Byte transferido = 0;
    private Object curso = null;
    private Object cargoTipo = null;
    private Object persona = null;
    private LocalDateTime created;
    private LocalDateTime updated;
}
