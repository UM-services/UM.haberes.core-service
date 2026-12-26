package um.haberes.core.hexagonal.liquidaciones.general.infrastructure.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonasLiquidablesUseCase;
import um.haberes.core.hexagonal.liquidaciones.general.domain.model.LiquidacionProceso;
import um.haberes.core.hexagonal.liquidaciones.general.infrastructure.service.LiquidacionProcesoService;
import um.haberes.core.hexagonal.liquidaciones.general.infrastructure.service.LiquidacionProcessor;

import java.util.List;

@Service
@Slf4j
public class MakeLiquidacionGeneralService {

    private final GetPersonasLiquidablesUseCase getPersonasLiquidablesUseCase;
    private final LiquidacionProcesoService liquidacionProcesoService;
    private final LiquidacionProcessor liquidacionProcessor;


    public MakeLiquidacionGeneralService(GetPersonasLiquidablesUseCase getPersonasLiquidablesUseCase,
                                         LiquidacionProcesoService liquidacionProcesoService,
                                         LiquidacionProcessor liquidacionProcessor) {
        this.getPersonasLiquidablesUseCase = getPersonasLiquidablesUseCase;
        this.liquidacionProcesoService = liquidacionProcesoService;
        this.liquidacionProcessor = liquidacionProcessor;
    }

    public LiquidacionProceso liquidacionGeneral(Integer anho, Integer mes, Boolean force) {
        var personas = getPersonasLiquidablesUseCase.getPersonasLiquidables();
        LiquidacionProceso proceso = liquidacionProcesoService.crearProceso(personas.size());
        liquidacionProcessor.procesarLiquidaciones(personas, anho, mes, force, proceso);
        return proceso;
    }

}
