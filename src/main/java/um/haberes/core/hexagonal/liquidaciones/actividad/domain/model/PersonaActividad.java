package um.haberes.core.hexagonal.liquidaciones.actividad.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class PersonaActividad {
    private Long legajoId;
    private BigDecimal documento;
    private String apellido;
    private String nombre;
    private OffsetDateTime nacimiento;
    private OffsetDateTime altaDocente;
    private int ajusteDocente;
    private OffsetDateTime altaAdministrativa;
    private int ajusteAdministrativo;
    private OffsetDateTime altaEtec;
    private String estadoCivil;
    private Integer situacionId;
    private Byte reemplazoDesarraigo;
    private Byte mitadDesarraigo;
    private String cuil;
    private int posgrado;
    private int estado;
    private String liquida;
    private int estadoAfip;
    private Integer dependenciaId;
    private String salida;
    private Long obraSocial;
    private Integer actividadAfip;
    private Integer localidadAfip;
    private int situacionAfip;
    private Integer modeloContratacionAfip;
    private LocalDateTime created;
    private LocalDateTime updated;
    public String getApellidoNombre() {
        return java.text.MessageFormat.format("{0}, {1}", this.apellido, this.nombre);
    }
}
