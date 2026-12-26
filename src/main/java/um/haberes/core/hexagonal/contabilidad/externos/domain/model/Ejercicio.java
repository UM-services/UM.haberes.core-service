package um.haberes.core.hexagonal.contabilidad.externos.domain.model;

import java.time.OffsetDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class Ejercicio {
    private Integer ejercicioId;
    private String nombre;
    private OffsetDateTime fechaInicio;
    private OffsetDateTime fechaFinal;
    private Byte bloqueado;
    private Integer ordenContableResultado;
    private Integer ordenContableBienesUso;
}
