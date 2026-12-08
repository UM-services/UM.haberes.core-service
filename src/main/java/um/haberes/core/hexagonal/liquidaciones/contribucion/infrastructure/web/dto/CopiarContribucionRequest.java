package um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CopiarContribucionRequest {

    private boolean sobrescribir;
}
