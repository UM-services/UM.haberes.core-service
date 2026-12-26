package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ControlAcreditacionFiltro {

    private Integer anho;

    private Integer mes;

    private LocalDate fechaPago;

    @Builder.Default
    private String salida = "T";

    @Builder.Default
    private Integer dependenciaId = 0;

    @Builder.Default
    private Integer codigoId = 0;

    @Builder.Default
    private Boolean cci = false;
}
