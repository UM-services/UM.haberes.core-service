package um.haberes.core.hexagonal.liquidaciones.formulario.infrastructure.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.haberes.core.hexagonal.facultad.domain.ports.in.GetAllFacultadesUseCase;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetAllCategoriasUseCase;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriasAsignablesUseCase;
import um.haberes.core.hexagonal.liquidaciones.formulario.infrastructure.web.dto.FormularioAsignacionCargo;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetAllDependenciasUseCase;

@Service
@RequiredArgsConstructor
public class FormularioAsignacionCargoService {
    private final GetAllCategoriasUseCase getAllCategoriasUseCase;
    private final GetCategoriasAsignablesUseCase getCategoriasAsignablesUseCase;
    private final GetAllDependenciasUseCase getAllDependenciasUseCase;
    private final GetAllFacultadesUseCase getAllFacultadesUseCase;

    public FormularioAsignacionCargo findData() {
        return new FormularioAsignacionCargo(
                getAllCategoriasUseCase.getAllCategorias(),
                getCategoriasAsignablesUseCase.getCategoriasAsignables(),
                getAllDependenciasUseCase.getAllDependencias(),
                getAllFacultadesUseCase.getAll());
    }
}
