package um.haberes.core.hexagonal.liquidaciones.anotador.domain.model;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Anotador {
    private Long anotadorId;
    private Long legajoId;
    private int anho;
    private int mes;
    private Integer facultadId;
    private String anotacion;
    private Byte visado;
    private String ipVisado;
    private String user;
    private String respuesta;
    private Byte autorizado;
    private Byte rechazado;
    private Byte rectorado;
    private Byte transferido;
    private Object persona;
    private Object facultad;
    private LocalDateTime created;
    private LocalDateTime updated;
}
