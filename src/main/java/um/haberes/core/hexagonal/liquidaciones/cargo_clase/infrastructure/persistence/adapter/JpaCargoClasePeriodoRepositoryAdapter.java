package um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClasePeriodo;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.DependenciaCargoClase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.FacultadCargoClase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.GeograficaCargoClase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.PersonaCargoClase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out.CargoClasePeriodoRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.out.CargoClaseRepository;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.entity.CargoClasePeriodoEntity;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.infrastructure.persistence.repository.JpaCargoClasePeriodoRepository;
import um.haberes.core.hexagonal.facultad.domain.ports.in.GetAllFacultadesUseCase;
import um.haberes.core.hexagonal.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.haberes.core.hexagonal.geografica.domain.ports.in.GetGeograficaByIdUseCase;
import um.haberes.core.hexagonal.geografica.domain.ports.in.GetGeograficasByIdsUseCase;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetDependenciaByIdUseCase;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetDependenciasByIdsUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaSnapshotByLegajoUseCase;

@Component
@RequiredArgsConstructor
public class JpaCargoClasePeriodoRepositoryAdapter implements CargoClasePeriodoRepository {
    private final JpaCargoClasePeriodoRepository repository;
    private final CargoClaseRepository cargoClaseRepository;
    private final GetPersonaSnapshotByLegajoUseCase personaUseCase;
    private final GetDependenciaByIdUseCase dependenciaUseCase;
    private final GetFacultadByIdUseCase facultadUseCase;
    private final GetGeograficaByIdUseCase geograficaUseCase;
    private final GetDependenciasByIdsUseCase dependenciasByIdsUseCase;
    private final GetAllFacultadesUseCase getAllFacultadesUseCase;
    private final GetGeograficasByIdsUseCase geograficasByIdsUseCase;

    @Override public List<CargoClasePeriodo> findAllByFacultadIdOrderByLegajoId(Integer facultadId) {
        return repository.findAllByFacultadIdOrderByLegajoId(facultadId).stream().map(this::toDomain).toList();
    }
    @Override public List<CargoClasePeriodo> findAllByLegajoIdOrderByCargoClasePeriodoIdDesc(Long legajoId) {
        return repository.findAllByLegajoIdOrderByCargoClasePeriodoIdDesc(legajoId).stream().map(this::toDomain).toList();
    }
    @Override public Optional<CargoClasePeriodo> findByCargoClasePeriodoId(Long cargoClasePeriodoId) {
        return repository.findByCargoClasePeriodoId(cargoClasePeriodoId).map(this::toDomain);
    }
    @Override public List<CargoClasePeriodo> findAllByCargoClasePeriodoIds(List<Long> cargoClasePeriodoIds) {
        if (cargoClasePeriodoIds == null || cargoClasePeriodoIds.isEmpty()) return List.of();
        List<CargoClasePeriodoEntity> entities = repository.findAllById(cargoClasePeriodoIds);
        if (entities.isEmpty()) return List.of();
        List<Long> legajoIds = entities.stream().map(CargoClasePeriodoEntity::getLegajoId)
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, PersonaCargoClase> personas = legajoIds.isEmpty() ? Map.of()
                : personaUseCase.findByLegajoIds(legajoIds).stream()
                        .collect(Collectors.toMap(p -> p.getLegajoId(), this::toPersonaCargoClase, (a, b) -> a));
        List<Long> cargoClaseIds = entities.stream().map(CargoClasePeriodoEntity::getCargoClaseId)
                .filter(Objects::nonNull).distinct().toList();
        Map<Long, um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClase> cargos =
                cargoClaseIds.isEmpty() ? Map.of()
                        : cargoClaseRepository.findAllByCargoClaseIds(cargoClaseIds).stream()
                                .collect(Collectors.toMap(
                                        um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClase::getCargoClaseId,
                                        c -> c, (a, b) -> a));
        Set<Integer> dependenciaIds = entities.stream().map(CargoClasePeriodoEntity::getDependenciaId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Integer, DependenciaCargoClase> dependencias = dependenciaIds.isEmpty() ? Map.of()
                : dependenciasByIdsUseCase.getDependenciasByIds(dependenciaIds).stream()
                        .collect(Collectors.toMap(
                                um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia::getDependenciaId,
                                this::toDependenciaCargoClase, (a, b) -> a));
        Set<Integer> facultadIds = entities.stream().map(CargoClasePeriodoEntity::getFacultadId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Integer, FacultadCargoClase> facultades = facultadIds.isEmpty() ? Map.of()
                : getAllFacultadesUseCase.getAll().stream()
                        .filter(f -> facultadIds.contains(f.getFacultadId()))
                        .collect(Collectors.toMap(
                                um.haberes.core.hexagonal.facultad.domain.model.Facultad::getFacultadId,
                                this::toFacultadCargoClase, (a, b) -> a));
        List<Integer> geograficaIds = entities.stream().map(CargoClasePeriodoEntity::getGeograficaId)
                .filter(Objects::nonNull).distinct().toList();
        Map<Integer, GeograficaCargoClase> geograficas = geograficaIds.isEmpty() ? Map.of()
                : geograficasByIdsUseCase.getGeograficasByIds(geograficaIds).stream()
                        .collect(Collectors.toMap(
                                um.haberes.core.hexagonal.geografica.domain.model.Geografica::getGeograficaId,
                                this::toGeograficaCargoClase, (a, b) -> a));
        return entities.stream().map(e -> toDomain(e,
                e.getLegajoId() == null ? null : personas.get(e.getLegajoId()),
                e.getCargoClaseId() == null ? null : cargos.get(e.getCargoClaseId()),
                e.getDependenciaId() == null ? null : dependencias.get(e.getDependenciaId()),
                e.getFacultadId() == null ? null : facultades.get(e.getFacultadId()),
                e.getGeograficaId() == null ? null : geograficas.get(e.getGeograficaId()))).toList();
    }
    @Override public CargoClasePeriodo save(CargoClasePeriodo c) {
        CargoClasePeriodoEntity e = repository.findByCargoClasePeriodoId(c.getCargoClasePeriodoId()).orElseGet(CargoClasePeriodoEntity::new);
        e.setCargoClasePeriodoId(c.getCargoClasePeriodoId()); e.setLegajoId(c.getLegajoId()); e.setCargoClaseId(c.getCargoClaseId());
        e.setDependenciaId(c.getDependenciaId()); e.setFacultadId(c.getFacultadId()); e.setGeograficaId(c.getGeograficaId());
        e.setPeriodoDesde(c.getPeriodoDesde()); e.setPeriodoHasta(c.getPeriodoHasta()); e.setHoras(c.getHoras());
        e.setValorHora(c.getValorHora()); e.setAplicaAdicional(c.getAplicaAdicional()); e.setDescripcion(c.getDescripcion());
        return toDomain(repository.save(e));
    }
    @Override public void deleteByCargoClasePeriodoId(Long cargoClasePeriodoId) { repository.deleteByCargoClasePeriodoId(cargoClasePeriodoId); }

    private CargoClasePeriodo toDomain(CargoClasePeriodoEntity e) {
        if (e == null) return null;
        var persona = e.getLegajoId() == null ? null : personaUseCase.findByLegajoId(e.getLegajoId())
                .map(this::toPersonaCargoClase).orElse(null);
        var cargoClase = e.getCargoClaseId() == null ? null : cargoClaseRepository.findByCargoClaseId(e.getCargoClaseId()).orElse(null);
        var d = e.getDependenciaId() == null ? null : dependenciaUseCase.getDependenciaById(e.getDependenciaId()).orElse(null);
        var f = e.getFacultadId() == null ? null : facultadUseCase.getById(e.getFacultadId()).orElse(null);
        var g = e.getGeograficaId() == null ? null : geograficaUseCase.getGeograficaById(e.getGeograficaId()).orElse(null);
        return toDomain(e, persona, cargoClase,
                d == null ? null : toDependenciaCargoClase(d),
                f == null ? null : toFacultadCargoClase(f),
                g == null ? null : toGeograficaCargoClase(g));
    }

    private CargoClasePeriodo toDomain(CargoClasePeriodoEntity e, PersonaCargoClase persona,
            um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClase cargoClase,
            DependenciaCargoClase dep, FacultadCargoClase fac, GeograficaCargoClase geo) {
        if (e == null) return null;
        return CargoClasePeriodo.builder().cargoClasePeriodoId(e.getCargoClasePeriodoId()).legajoId(e.getLegajoId())
                .cargoClaseId(e.getCargoClaseId()).dependenciaId(e.getDependenciaId()).facultadId(e.getFacultadId())
                .geograficaId(e.getGeograficaId()).periodoDesde(e.getPeriodoDesde()).periodoHasta(e.getPeriodoHasta())
                .horas(e.getHoras()).valorHora(e.getValorHora()).aplicaAdicional(e.getAplicaAdicional())
                .descripcion(e.getDescripcion()).persona(persona).cargoClase(cargoClase).dependencia(dep)
                .facultad(fac).geografica(geo).created(e.getCreated()).updated(e.getUpdated()).build();
    }

    private PersonaCargoClase toPersonaCargoClase(um.haberes.core.hexagonal.personas.persona.domain.model.PersonaSnapshot p) {
        if (p == null) return null;
        return PersonaCargoClase.builder()
                .legajoId(p.getLegajoId()).documento(p.getDocumento()).apellido(p.getApellido()).nombre(p.getNombre())
                .nacimiento(p.getNacimiento()).altaDocente(p.getAltaDocente()).ajusteDocente(p.getAjusteDocente())
                .altaAdministrativa(p.getAltaAdministrativa()).ajusteAdministrativo(p.getAjusteAdministrativo())
                .altaEtec(p.getAltaEtec()).estadoCivil(p.getEstadoCivil()).situacionId(p.getSituacionId())
                .reemplazoDesarraigo(p.getReemplazoDesarraigo()).mitadDesarraigo(p.getMitadDesarraigo()).cuil(p.getCuil())
                .posgrado(p.getPosgrado()).estado(p.getEstado()).liquida(p.getLiquida()).estadoAfip(p.getEstadoAfip())
                .dependenciaId(p.getDependenciaId()).salida(p.getSalida()).obraSocial(p.getObraSocial())
                .actividadAfip(p.getActividadAfip()).localidadAfip(p.getLocalidadAfip()).situacionAfip(p.getSituacionAfip())
                .modeloContratacionAfip(p.getModeloContratacionAfip()).created(p.getCreated()).updated(p.getUpdated()).build();
    }

    private DependenciaCargoClase toDependenciaCargoClase(um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia d) {
        if (d == null) return null;
        return DependenciaCargoClase.builder().dependenciaId(d.getDependenciaId())
                .nombre(d.getNombre()).acronimo(d.getAcronimo()).facultadId(d.getFacultadId()).geograficaId(d.getGeograficaId())
                .created(d.getCreated()).updated(d.getUpdated()).build();
    }

    private FacultadCargoClase toFacultadCargoClase(um.haberes.core.hexagonal.facultad.domain.model.Facultad f) {
        if (f == null) return null;
        return FacultadCargoClase.builder().facultadId(f.getFacultadId()).nombre(f.getNombre())
                .reducido(f.getReducido()).server(f.getServer()).backendServer(f.getBackendServer()).backendPort(f.getBackendPort())
                .dbName(f.getDbName()).dsn(f.getDsn()).created(f.getCreated()).updated(f.getUpdated()).build();
    }

    private GeograficaCargoClase toGeograficaCargoClase(um.haberes.core.hexagonal.geografica.domain.model.Geografica g) {
        if (g == null) return null;
        return GeograficaCargoClase.builder().geograficaId(g.getGeograficaId())
                .nombre(g.getNombre()).reducido(g.getReducido()).desarraigo(g.getDesarraigo())
                .geograficaIdReemplazo(g.getGeograficaIdReemplazo()).created(g.getCreated()).updated(g.getUpdated()).build();
    }
}
