package um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out;

import java.util.List;
import java.util.Optional;

import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.InelegibilidadIndividual;

public interface ReglasIndividualGateway {

    boolean estaBloqueada(Byte bloqueado);

    Optional<InelegibilidadIndividual> bloqueo(Byte bloqueado, boolean forzar);

    Optional<InelegibilidadIndividual> validarPersona(Long legajoId, Integer anho, Integer mes);

    boolean periodoLiquidable(Long legajoId, Integer anho, Integer mes, List<Integer> codigosNovedades);

    boolean hayControl(Integer anho, Integer mes);
}
