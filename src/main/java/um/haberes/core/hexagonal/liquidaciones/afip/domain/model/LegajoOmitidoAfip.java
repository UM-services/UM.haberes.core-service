package um.haberes.core.hexagonal.liquidaciones.afip.domain.model;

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
public class LegajoOmitidoAfip {

    private Long legajoId;

    private String apellidoNombre;

    private String motivo;
}
