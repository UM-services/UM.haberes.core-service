package um.haberes.core.hexagonal.liquidaciones.individual.application.usecases;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.AntiguedadGateway;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.CargoLiquidacionView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.CargoLiquidacionGateway;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.CargoClaseGateway;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.ControlPeriodoGateway;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.ControlView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.ItemGateway;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.LiquidacionGateway;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.LiquidacionView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.NovedadGateway;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.NovedadView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.PersonaView;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.out.PersonaGateway;
import um.haberes.core.hexagonal.liquidaciones.individual.application.service.LiquidacionIndividualReglas;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.model.FichaLiquidacionIndividual;
import um.haberes.core.hexagonal.liquidaciones.individual.domain.ports.in.ObtenerFichaLiquidacionIndividualUseCase;

@Component
@RequiredArgsConstructor
public class ObtenerFichaLiquidacionIndividualUseCaseImpl implements ObtenerFichaLiquidacionIndividualUseCase {

    private final PersonaGateway personaGateway;

    private final ControlPeriodoGateway controlCrossSlice;

    private final LiquidacionGateway liquidacionGateway;

    private final AntiguedadGateway antiguedadGateway;

    private final CargoLiquidacionGateway cargoLiquidacionGateway;

    private final CargoClaseGateway cargoClaseCrossSlice;

    private final NovedadGateway novedadCrossSlice;

    private final ItemGateway itemGateway;

    private final LiquidacionIndividualReglas reglas;

    @Override
    public Optional<FichaLiquidacionIndividual> obtener(Long legajoId, Integer anho, Integer mes) {
        Optional<PersonaView> persona = personaGateway.porLegajo(legajoId);
        if (persona.isEmpty()) {
            return Optional.empty();
        }
        Optional<ControlView> control = controlCrossSlice.porPeriodo(anho, mes);
        Optional<LiquidacionView> liquidacion = liquidacionGateway.porClaveUnica(legajoId, anho, mes);

        List<CargoLiquidacionView> cargos = cargoLiquidacionGateway.porLegajo(legajoId, anho, mes);
        List<CargoLiquidacionView> docentes = cargos.stream().filter(CargoLiquidacionView::docente).toList();
        List<CargoLiquidacionView> noDocentes = cargos.stream().filter(cargo -> !cargo.docente()).toList();
        List<NovedadView> novedades = novedadCrossSlice.porLegajo(legajoId, anho, mes);

        return Optional.of(new FichaLiquidacionIndividual(
                legajoId, anho, mes,
                persona.get(),
                control.orElse(null),
                liquidacion.orElse(null),
                antiguedadGateway.porLegajo(legajoId, anho, mes),
                docentes,
                noDocentes,
                cargoClaseCrossSlice.porLegajo(legajoId, anho, mes),
                novedades,
                itemGateway.porLegajo(legajoId, anho, mes),
                reglas.acciones(liquidacion, control.isPresent())));
    }
}
