package um.haberes.core.hexagonal.liquidaciones.actividad.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.Actividad;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.DependenciaActividad;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.model.PersonaActividad;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.out.ActividadRepository;
import um.haberes.core.hexagonal.liquidaciones.actividad.infrastructure.persistence.entity.ActividadEntity;
import um.haberes.core.hexagonal.liquidaciones.actividad.infrastructure.persistence.repository.JpaActividadRepository;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetDependenciaByIdUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaSnapshotByLegajoUseCase;

@Component
@RequiredArgsConstructor
public class JpaActividadRepositoryAdapter implements ActividadRepository {
    private final JpaActividadRepository repository;
    private final GetPersonaSnapshotByLegajoUseCase personaUseCase;
    private final GetDependenciaByIdUseCase dependenciaUseCase;

    @Override public List<Actividad> findAllByLegajoId(Long legajoId) {
        return repository.findAllByLegajoId(legajoId, Sort.by("anho", "mes").ascending()).stream().map(this::toDomain).toList();
    }
    @Override public Optional<Actividad> findByLegajoIdAndAnhoAndMes(Long legajoId, Integer anho, Integer mes) {
        return repository.findByLegajoIdAndAnhoAndMes(legajoId, anho, mes).map(this::toDomain);
    }
    @Override public List<Actividad> findAllByAnhoAndMes(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes).stream().map(this::toDomain).toList();
    }
    @Override public Optional<Actividad> findById(Long actividadId) { return repository.findById(actividadId).map(this::toDomain); }
    @Override public Actividad save(Actividad actividad) { return toDomain(repository.save(toEntity(actividad))); }

    private ActividadEntity toEntity(Actividad a) {
        ActividadEntity e = new ActividadEntity();
        e.setActividadId(a.getActividadId()); e.setLegajoId(a.getLegajoId()); e.setAnho(a.getAnho()); e.setMes(a.getMes());
        e.setDocente(a.getDocente()); e.setOtras(a.getOtras()); e.setClases(a.getClases()); e.setDependenciaId(a.getDependenciaId());
        return e;
    }
    private Actividad toDomain(ActividadEntity e) {
        if (e == null) return null;
        var p = e.getLegajoId() == null ? null : personaUseCase.findByLegajoId(e.getLegajoId()).orElse(null);
        var d = e.getDependenciaId() == null ? null : dependenciaUseCase.getDependenciaById(e.getDependenciaId()).orElse(null);
        PersonaActividad persona = p == null ? null : PersonaActividad.builder()
                .legajoId(p.getLegajoId()).documento(p.getDocumento()).apellido(p.getApellido()).nombre(p.getNombre())
                .nacimiento(p.getNacimiento()).altaDocente(p.getAltaDocente()).ajusteDocente(p.getAjusteDocente())
                .altaAdministrativa(p.getAltaAdministrativa()).ajusteAdministrativo(p.getAjusteAdministrativo())
                .altaEtec(p.getAltaEtec()).estadoCivil(p.getEstadoCivil()).situacionId(p.getSituacionId())
                .reemplazoDesarraigo(p.getReemplazoDesarraigo()).mitadDesarraigo(p.getMitadDesarraigo()).cuil(p.getCuil())
                .posgrado(p.getPosgrado()).estado(p.getEstado()).liquida(p.getLiquida()).estadoAfip(p.getEstadoAfip())
                .dependenciaId(p.getDependenciaId()).salida(p.getSalida()).obraSocial(p.getObraSocial())
                .actividadAfip(p.getActividadAfip()).localidadAfip(p.getLocalidadAfip()).situacionAfip(p.getSituacionAfip())
                .modeloContratacionAfip(p.getModeloContratacionAfip()).created(p.getCreated()).updated(p.getUpdated()).build();
        DependenciaActividad dependencia = d == null ? null : DependenciaActividad.builder()
                .dependenciaId(d.getDependenciaId()).nombre(d.getNombre()).acronimo(d.getAcronimo())
                .facultadId(d.getFacultadId()).geograficaId(d.getGeograficaId()).build();
        return Actividad.builder().actividadId(e.getActividadId()).legajoId(e.getLegajoId()).anho(e.getAnho()).mes(e.getMes())
                .docente(e.getDocente()).otras(e.getOtras()).clases(e.getClases()).dependenciaId(e.getDependenciaId())
                .persona(persona).dependencia(dependencia).created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
