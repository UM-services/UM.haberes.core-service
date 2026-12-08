package um.haberes.core.hexagonal.liquidaciones.recibo.domain.model;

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
public class ReciboEvento {

    private Long reciboEventoId;
    private Long reciboId;
    private String evento;
    private Long usuarioId;
    private LocalDateTime fecha;
    private String ip;
    private String detalle;
}
