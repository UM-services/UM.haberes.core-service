package um.haberes.core.hexagonal.liquidaciones.formulario.infrastructure.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.haberes.core.hexagonal.liquidaciones.formulario.infrastructure.web.dto.FormularioImprimir;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.ports.in.LegajoControlQueryUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetContactosByLegajoIdsUseCase;

@Service
@RequiredArgsConstructor
public class FormularioImprimirService {
    private final LegajoControlQueryUseCase legajoControlQueryUseCase;
    private final GetContactosByLegajoIdsUseCase getContactosByLegajoIdsUseCase;

    public FormularioImprimir findData(Integer anho, Integer mes, Integer dependenciaId, String filtro) {
        var legajoControls = legajoControlQueryUseCase.findAllDependenciaByPeriodo(anho, mes, dependenciaId, filtro);
        return new FormularioImprimir(legajoControls, getContactosByLegajoIdsUseCase.getContactosByLegajoIds(
                legajoControls.stream().map(legajoControl -> legajoControl.getLegajoId()).toList()));
    }
}
