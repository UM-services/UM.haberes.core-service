package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
public class OrdenPagoAcreditacionResponse {

    private Integer anho;

    private Integer mes;

    private LocalDate fechaPago;

    @Builder.Default
    private List<OrdenPagoAcreditacionBancoResponse> bancos = new ArrayList<>();

    private OrdenPagoAcreditacionOrdenResponse orden;
}
