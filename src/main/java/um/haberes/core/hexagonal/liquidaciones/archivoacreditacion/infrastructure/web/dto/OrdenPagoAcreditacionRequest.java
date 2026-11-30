package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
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
public class OrdenPagoAcreditacionRequest {

    @NotNull
    private Integer anho;

    @NotNull
    @Min(1)
    @Max(12)
    private Integer mes;

    @NotNull
    private LocalDate fechaPago;

    /** Permite generar la orden con un solo banco. */
    @Builder.Default
    private boolean forzarParcial = false;
}
