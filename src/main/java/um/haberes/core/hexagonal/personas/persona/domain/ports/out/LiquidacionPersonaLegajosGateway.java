package um.haberes.core.hexagonal.personas.persona.domain.ports.out;

import java.util.List;

public interface LiquidacionPersonaLegajosGateway {
    List<Long> legajosLiquidados(Integer anho, Integer mes);
    List<Long> legajosLiquidadosEntre(Integer anho, Integer mesDesde, Integer mesHasta);
}
