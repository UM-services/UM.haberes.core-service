package um.haberes.core.hexagonal.liquidaciones.actividad.application.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.actividad.application.exception.ActividadException;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.Actividad;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.ActividadPeriodo;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.out.ActividadPeriodoRepository;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in.CreateActividadUseCase;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in.GetActividadByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in.GetActividadByUniqueUseCase;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in.GetActividadPeriodoByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in.UpdateActividadUseCase;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.out.ActividadRepository;

@Service
@RequiredArgsConstructor
public class ActividadService implements GetActividadByLegajoUseCase, GetActividadByUniqueUseCase,
        CreateActividadUseCase, UpdateActividadUseCase, GetActividadPeriodoByLegajoUseCase {
    private final ActividadRepository repository;
    private final ActividadPeriodoRepository actividadPeriodoRepository;

    public List<Actividad> findAllByLegajoId(Long legajoId) { return repository.findAllByLegajoId(legajoId); }
    public List<ActividadPeriodo> findAllByPeriodo(Long legajoId, Integer anho, Integer mes) {
        return actividadPeriodoRepository.findAllByLegajoIdAndPeriodoGreaterThanEqual(legajoId, (long) anho * 100 + mes);
    }
    public Actividad findByUnique(Long legajoId, Integer anho, Integer mes) {
        return repository.findByLegajoIdAndAnhoAndMes(legajoId, anho, mes)
                .orElseThrow(() -> new ActividadException(legajoId, anho, mes));
    }
    public List<Actividad> findAllByAnhoAndMes(Integer anho, Integer mes) { return repository.findAllByAnhoAndMes(anho, mes); }
    public Actividad add(Actividad actividad) { return repository.save(actividad); }
    @Override
    public java.util.Optional<Actividad> findOptional(Long legajoId, Integer anho, Integer mes) {
        return repository.findByLegajoIdAndAnhoAndMes(legajoId, anho, mes);
    }

    @Override
    public Actividad add(Long legajoId, Integer anho, Integer mes, Byte docente, Byte otras, Byte clases,
                         Integer dependenciaId) {
        Actividad actividad = new Actividad();
        actividad.setLegajoId(legajoId);
        actividad.setAnho(anho);
        actividad.setMes(mes);
        actividad.setDocente(docente);
        actividad.setOtras(otras);
        actividad.setClases(clases);
        actividad.setDependenciaId(dependenciaId);
        return repository.save(actividad);
    }

    @Override
    public java.util.Optional<Actividad> updateValues(Long actividadId, Byte docente, Byte otras, Byte clases,
                                                      Integer dependenciaId) {
        return repository.findById(actividadId).map(actividad -> {
            actividad.setDocente(docente);
            actividad.setOtras(otras);
            actividad.setClases(clases);
            actividad.setDependenciaId(dependenciaId);
            return repository.save(actividad);
        });
    }

    public Actividad update(Actividad newActividad, Long actividadId) {
        return repository.findById(actividadId).map(actividad -> {
            actividad.setDocente(newActividad.getDocente());
            actividad.setOtras(newActividad.getOtras());
            actividad.setClases(newActividad.getClases());
            actividad.setDependenciaId(newActividad.getDependenciaId());
            return repository.save(actividad);
        }).orElseThrow(() -> new ActividadException(actividadId));
    }
}
