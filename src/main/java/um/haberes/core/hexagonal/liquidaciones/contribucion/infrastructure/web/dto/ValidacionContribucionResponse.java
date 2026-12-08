package um.haberes.core.hexagonal.liquidaciones.contribucion.infrastructure.web.dto;

import java.util.List;

public record ValidacionContribucionResponse(boolean valido, List<String> errores) {
}
