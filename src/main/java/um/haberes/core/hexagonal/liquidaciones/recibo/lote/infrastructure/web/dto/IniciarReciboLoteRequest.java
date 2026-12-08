package um.haberes.core.hexagonal.liquidaciones.recibo.lote.infrastructure.web.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class IniciarReciboLoteRequest {

    private String tipo;
    private List<Long> legajoIds;
}
