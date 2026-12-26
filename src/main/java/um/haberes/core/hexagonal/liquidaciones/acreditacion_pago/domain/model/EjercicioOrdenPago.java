package um.haberes.core.hexagonal.liquidaciones.acreditacion_pago.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class EjercicioOrdenPago {
    private Integer ejercicioId;
}
