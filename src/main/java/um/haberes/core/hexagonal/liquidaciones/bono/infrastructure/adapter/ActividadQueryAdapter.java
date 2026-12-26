package um.haberes.core.hexagonal.liquidaciones.bono.infrastructure.adapter;

import java.util.Optional;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in.CreateActividadUseCase;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in.GetActividadByUniqueUseCase;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in.UpdateActividadUseCase;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.model.Actividad;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.ports.out.ActividadRepository;

@Component
@RequiredArgsConstructor
public class ActividadQueryAdapter implements ActividadRepository {

    private final GetActividadByUniqueUseCase getActividadByUniqueUseCase;
    private final CreateActividadUseCase createActividadUseCase;
    private final UpdateActividadUseCase updateActividadUseCase;

    @Override
    public Optional<Actividad> findByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes) {
        return getActividadByUniqueUseCase.findOptional(legajoId, anho, mes)
                .map(a -> Actividad.builder()
                        .actividadId(a.getActividadId()).legajoId(a.getLegajoId()).anho(a.getAnho())
                        .mes(a.getMes()).docente(a.getDocente()).otras(a.getOtras())
                        .clases(a.getClases()).dependenciaId(a.getDependenciaId()).build());
    }

    @Override
    public Actividad save(Actividad domain) {
        var saved = domain.getActividadId() == null
                ? createActividadUseCase.add(domain.getLegajoId(), domain.getAnho(), domain.getMes(),
                        domain.getDocente(), domain.getOtras(), domain.getClases(), domain.getDependenciaId())
                : updateActividadUseCase.updateValues(domain.getActividadId(), domain.getDocente(),
                        domain.getOtras(), domain.getClases(), domain.getDependenciaId()).orElse(null);
        if (saved == null) return null;
        return Actividad.builder()
                .actividadId(saved.getActividadId()).legajoId(saved.getLegajoId()).anho(saved.getAnho())
                .mes(saved.getMes()).docente(saved.getDocente()).otras(saved.getOtras())
                .clases(saved.getClases()).dependenciaId(saved.getDependenciaId()).build();
    }
}
