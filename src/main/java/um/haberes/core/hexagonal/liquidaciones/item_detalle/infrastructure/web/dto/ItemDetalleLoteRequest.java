package um.haberes.core.hexagonal.liquidaciones.item_detalle.infrastructure.web.dto;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemDetalleLoteRequest {

    @NotNull
    private List<Long> legajoIds = new ArrayList<>();
}
