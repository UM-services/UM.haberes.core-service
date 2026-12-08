package um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CalculoContribucionRequest {

    /** Vacío o null = todos los legajos liquidados del período. */
    private List<Long> legajoIds;
}
