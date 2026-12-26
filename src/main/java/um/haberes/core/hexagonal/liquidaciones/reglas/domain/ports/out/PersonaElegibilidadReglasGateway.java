package um.haberes.core.hexagonal.liquidaciones.reglas.domain.ports.out;

import java.util.Optional;

import um.haberes.core.hexagonal.liquidaciones.reglas.domain.model.PersonaReglasView;

public interface PersonaElegibilidadReglasGateway {

    Optional<PersonaReglasView> porLegajo(Long legajoId);

    void marcarNoLiquida(Long legajoId);
}
