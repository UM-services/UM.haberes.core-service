package um.haberes.core.hexagonal.liquidaciones.adicional.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.haberes.core.hexagonal.geografica.domain.ports.in.GetGeograficaByIdUseCase;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.AdicionalCursoTabla;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.FacultadAdicionalCurso;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.model.GeograficaAdicionalCurso;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.out.AdicionalCursoRangoRepository;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.out.AdicionalCursoTablaRepository;
import um.haberes.core.hexagonal.liquidaciones.adicional.infrastructure.persistence.entity.AdicionalCursoTablaEntity;
import um.haberes.core.hexagonal.liquidaciones.adicional.infrastructure.persistence.repository.JpaAdicionalCursoTablaRepository;

@Component
@RequiredArgsConstructor
public class JpaAdicionalCursoTablaRepositoryAdapter implements AdicionalCursoTablaRepository {
    private final JpaAdicionalCursoTablaRepository repository;
    private final AdicionalCursoRangoRepository rangoRepository;
    private final GetFacultadByIdUseCase facultadUseCase;
    private final GetGeograficaByIdUseCase geograficaUseCase;

    @Override public List<AdicionalCursoTabla> findAll() { return repository.findAll().stream().map(this::toDomain).toList(); }
    @Override public Optional<AdicionalCursoTabla> findByAdicionalCursoTablaId(Long id) { return repository.findByAdicionalCursoTablaId(id).map(this::toDomain); }
    @Override public Optional<AdicionalCursoTabla> findByFacultadIdAndGeograficaIdIsNullAndPeriodoDesdeLessThanEqualAndPeriodoHastaGreaterThanEqual(
            Integer facultadId, Long desde, Long hasta) {
        return repository.findByFacultadIdAndGeograficaIdIsNullAndPeriodoDesdeLessThanEqualAndPeriodoHastaGreaterThanEqual(facultadId, desde, hasta).map(this::toDomain);
    }
    @Override public Optional<AdicionalCursoTabla> findByFacultadIdAndGeograficaIdAndPeriodoDesdeLessThanEqualAndPeriodoHastaGreaterThanEqual(
            Integer facultadId, Integer geograficaId, Long desde, Long hasta) {
        return repository.findByFacultadIdAndGeograficaIdAndPeriodoDesdeLessThanEqualAndPeriodoHastaGreaterThanEqual(facultadId, geograficaId, desde, hasta).map(this::toDomain);
    }
    @Override public List<AdicionalCursoTabla> findAllByFacultadIdInAndPeriodoDesdeLessThanEqualAndPeriodoHastaGreaterThanEqual(
            Set<Integer> facultadIds, Long desde, Long hasta) {
        return repository.findAllByFacultadIdInAndPeriodoDesdeLessThanEqualAndPeriodoHastaGreaterThanEqual(facultadIds, desde, hasta).stream().map(this::toDomain).toList();
    }

    private AdicionalCursoTabla toDomain(AdicionalCursoTablaEntity e) {
        if (e == null) return null;
        FacultadAdicionalCurso facultad = e.getFacultadId() == null ? null
                : facultadUseCase.getById(e.getFacultadId()).map(f -> FacultadAdicionalCurso.builder()
                        .facultadId(f.getFacultadId()).nombre(f.getNombre()).reducido(f.getReducido())
                        .server(f.getServer()).backendServer(f.getBackendServer()).backendPort(f.getBackendPort())
                        .dbName(f.getDbName()).dsn(f.getDsn()).created(f.getCreated()).updated(f.getUpdated()).build()).orElse(null);
        GeograficaAdicionalCurso geografica = e.getGeograficaId() == null ? null
                : geograficaUseCase.getGeograficaById(e.getGeograficaId()).map(g -> GeograficaAdicionalCurso.builder()
                        .geograficaId(g.getGeograficaId()).nombre(g.getNombre()).reducido(g.getReducido())
                        .desarraigo(g.getDesarraigo()).geograficaIdReemplazo(g.getGeograficaIdReemplazo())
                        .created(g.getCreated()).updated(g.getUpdated()).build()).orElse(null);
        return AdicionalCursoTabla.builder().adicionalCursoTablaId(e.getAdicionalCursoTablaId())
                .periodoDesde(e.getPeriodoDesde()).periodoHasta(e.getPeriodoHasta())
                .facultadId(e.getFacultadId()).geograficaId(e.getGeograficaId()).facultad(facultad).geografica(geografica)
                .adicionalCursoRangos(rangoRepository.findAllByAdicionalCursoTablaIdOrderByHorasDesde(e.getAdicionalCursoTablaId()))
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
