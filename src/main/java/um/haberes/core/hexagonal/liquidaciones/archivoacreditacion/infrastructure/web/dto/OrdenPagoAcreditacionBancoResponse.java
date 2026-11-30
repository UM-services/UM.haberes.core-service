package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
public class OrdenPagoAcreditacionBancoResponse {

    private String banco;

    private String jobId;

    private String estado;

    private Integer cantidad;

    private BigDecimal total;

    private boolean completo;

    private LocalDateTime generadoEn;
}
