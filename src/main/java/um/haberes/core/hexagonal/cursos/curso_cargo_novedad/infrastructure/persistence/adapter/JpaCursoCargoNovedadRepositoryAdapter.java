package um.haberes.core.hexagonal.cursos.curso_cargo_novedad.infrastructure.persistence.adapter;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.cursos.curso_cargo_novedad.domain.model.CursoCargoNovedad;
import um.haberes.core.hexagonal.cursos.curso_cargo_novedad.domain.ports.out.CursoCargoNovedadRepository;
import um.haberes.core.hexagonal.cursos.curso_cargo_novedad.infrastructure.persistence.entity.CursoCargoNovedadEntity;
import um.haberes.core.hexagonal.cursos.curso_cargo_novedad.infrastructure.persistence.repository.JpaCursoCargoNovedadRepository;

@Component
@RequiredArgsConstructor
public class JpaCursoCargoNovedadRepositoryAdapter implements CursoCargoNovedadRepository {
    private final JpaCursoCargoNovedadRepository repository;

    private static final Sort SORT_PERSONA_CARGO = Sort.by("persona.apellido").ascending()
            .and(Sort.by("persona.nombre")).ascending()
            .and(Sort.by("cargoTipo.aCargo").descending())
            .and(Sort.by("cargoTipoId").ascending());
    private static final Sort SORT_PERSONA_CURSO = Sort.by("persona.apellido").ascending()
            .and(Sort.by("persona.nombre")).ascending()
            .and(Sort.by("curso.nombre")).ascending();
    private static final Sort SORT_CARGO = Sort.by("cargoTipo.aCargo").descending()
            .and(Sort.by("cargoTipoId").ascending());

    @Override public List<CursoCargoNovedad> findAllByAnhoAndMesAndAutorizadoAndRechazado(Integer anho, Integer mes, Byte autorizado, Byte rechazado) {
        return list(repository.findAllByAnhoAndMesAndAutorizadoAndRechazado(anho, mes, autorizado, rechazado));
    }
    @Override public List<CursoCargoNovedad> findAllByAnhoAndMesAndAutorizadoAndRechazadoOrderByPersonaCurso(Integer anho, Integer mes, Byte autorizado, Byte rechazado) {
        return list(repository.findAllByAnhoAndMesAndAutorizadoAndRechazado(anho, mes, autorizado, rechazado, SORT_PERSONA_CURSO));
    }
    @Override public List<CursoCargoNovedad> findAllByAnhoAndMesAndAutorizadoOrderByPersonaCargo(Integer anho, Integer mes, Byte autorizado) {
        return list(repository.findAllByAnhoAndMesAndAutorizado(anho, mes, autorizado, SORT_PERSONA_CARGO));
    }
    @Override public List<CursoCargoNovedad> findAllByAnhoAndMesAndRechazadoOrderByPersonaCargo(Integer anho, Integer mes, Byte rechazado) {
        return list(repository.findAllByAnhoAndMesAndRechazado(anho, mes, rechazado, SORT_PERSONA_CARGO));
    }
    @Override public List<CursoCargoNovedad> findAllByAnhoAndMesAndBajaAndAutorizadoAndRechazadoOrderByPersonaCargo(Integer anho, Integer mes, Byte baja, Byte autorizado, Byte rechazado) {
        return list(repository.findAllByAnhoAndMesAndBajaAndAutorizadoAndRechazado(anho, mes, baja, autorizado, rechazado, SORT_PERSONA_CARGO));
    }
    @Override public List<CursoCargoNovedad> findAllByCursoIdAndAnhoAndMesAndAltaAndAutorizadoAndRechazadoOrderByCargo(Long cursoId, Integer anho, Integer mes, Byte alta, Byte autorizado, Byte rechazado) {
        return list(repository.findAllByCursoIdAndAnhoAndMesAndAltaAndAutorizadoAndRechazado(cursoId, anho, mes, alta, autorizado, rechazado, SORT_CARGO));
    }
    @Override public List<CursoCargoNovedad> findAllByCursoIdAndAnhoAndMesAndCambioAndAutorizadoAndRechazadoOrderByCargo(Long cursoId, Integer anho, Integer mes, Byte cambio, Byte autorizado, Byte rechazado) {
        return list(repository.findAllByCursoIdAndAnhoAndMesAndCambioAndAutorizadoAndRechazado(cursoId, anho, mes, cambio, autorizado, rechazado, SORT_CARGO));
    }
    @Override public List<CursoCargoNovedad> findAllByAnhoAndMesAndBajaAndAutorizadoOrderByPersonaCargo(Integer anho, Integer mes, Byte baja, Byte autorizado) {
        return list(repository.findAllByAnhoAndMesAndBajaAndAutorizado(anho, mes, baja, autorizado, SORT_PERSONA_CARGO));
    }
    @Override public List<CursoCargoNovedad> findAllByAnhoAndMesAndBajaAndRechazadoOrderByPersonaCargo(Integer anho, Integer mes, Byte baja, Byte rechazado) {
        return list(repository.findAllByAnhoAndMesAndBajaAndRechazado(anho, mes, baja, rechazado, SORT_PERSONA_CARGO));
    }
    @Override public List<CursoCargoNovedad> findAllByCursoIdAndAnhoAndMesAndBajaAndAutorizadoAndRechazadoOrderByCargo(Long cursoId, Integer anho, Integer mes, Byte baja, Byte autorizado, Byte rechazado) {
        return list(repository.findAllByCursoIdAndAnhoAndMesAndBajaAndAutorizadoAndRechazado(cursoId, anho, mes, baja, autorizado, rechazado, SORT_CARGO));
    }
    @Override public List<CursoCargoNovedad> findAllByCursoIdAndAnhoAndMesAndAutorizadoAndLegajoId(Long cursoId, Integer anho, Integer mes, Byte autorizado, Long legajoId) {
        return list(repository.findAllByCursoIdAndAnhoAndMesAndAutorizadoAndLegajoId(cursoId, anho, mes, autorizado, legajoId));
    }
    @Override public List<CursoCargoNovedad> findAllByCursoIdAndAnhoAndMesAndRechazadoAndLegajoId(Long cursoId, Integer anho, Integer mes, Byte rechazado, Long legajoId) {
        return list(repository.findAllByCursoIdAndAnhoAndMesAndRechazadoAndLegajoId(cursoId, anho, mes, rechazado, legajoId));
    }
    @Override public List<CursoCargoNovedad> findAllByCursoIdAndAnhoAndMesAndAutorizadoAndRechazadoAndLegajoId(Long cursoId, Integer anho, Integer mes, Byte autorizado, Byte rechazado, Long legajoId) {
        return list(repository.findAllByCursoIdAndAnhoAndMesAndAutorizadoAndRechazadoAndLegajoId(cursoId, anho, mes, autorizado, rechazado, legajoId));
    }
    @Override public List<CursoCargoNovedad> findAllByCursoFacultadIdAndAnhoAndMes(Integer facultadId, Integer anho, Integer mes) {
        return list(repository.findAllByCursoFacultadIdAndAnhoAndMes(facultadId, anho, mes));
    }
    @Override public List<CursoCargoNovedad> findAllByCursoFacultadIdAndCursoGeograficaIdAndAnhoAndMesAndAltaOrderByCursoNombre(Integer facultadId, Integer geograficaId, Integer anho, Integer mes, Byte alta) {
        return list(repository.findAllByCursoFacultadIdAndCursoGeograficaIdAndAnhoAndMesAndAltaOrderByCursoNombre(facultadId, geograficaId, anho, mes, alta));
    }
    @Override public List<CursoCargoNovedad> findAllByCursoFacultadIdAndCursoGeograficaIdAndAnhoAndMesAndCambioOrderByCursoNombre(Integer facultadId, Integer geograficaId, Integer anho, Integer mes, Byte cambio) {
        return list(repository.findAllByCursoFacultadIdAndCursoGeograficaIdAndAnhoAndMesAndCambioOrderByCursoNombre(facultadId, geograficaId, anho, mes, cambio));
    }
    @Override public List<CursoCargoNovedad> findAllByCursoFacultadIdAndCursoGeograficaIdAndAnhoAndMesAndBajaOrderByCursoNombre(Integer facultadId, Integer geograficaId, Integer anho, Integer mes, Byte baja) {
        return list(repository.findAllByCursoFacultadIdAndCursoGeograficaIdAndAnhoAndMesAndBajaOrderByCursoNombre(facultadId, geograficaId, anho, mes, baja));
    }
    @Override public Optional<CursoCargoNovedad> findByCursoCargoNovedadId(Long cursoCargoNovedadId) {
        return repository.findByCursoCargoNovedadId(cursoCargoNovedadId).map(this::toDomain);
    }
    @Override public Optional<CursoCargoNovedad> findByLegajoIdAndCursoIdAndAnhoAndMes(Long legajoId, Long cursoId, Integer anho, Integer mes) {
        return repository.findByLegajoIdAndCursoIdAndAnhoAndMes(legajoId, cursoId, anho, mes).map(this::toDomain);
    }
    @Override public Optional<CursoCargoNovedad> findByCursoIdAndAnhoAndMesAndCargoTipoIdAndLegajoId(Long cursoId, Integer anho, Integer mes, Integer cargoTipoId, Long legajoId) {
        return repository.findByCursoIdAndAnhoAndMesAndCargoTipoIdAndLegajoId(cursoId, anho, mes, cargoTipoId, legajoId).map(this::toDomain);
    }
    @Override public void deleteAllByLegajoIdAndCursoIdAndAnhoAndMesAndAutorizadoAndRechazado(Long legajoId, Long cursoId, Integer anho, Integer mes, Byte autorizado, Byte rechazado) {
        repository.deleteAllByLegajoIdAndCursoIdAndAnhoAndMesAndAutorizadoAndRechazado(legajoId, cursoId, anho, mes, autorizado, rechazado);
    }
    @Override public void deleteByCursoCargoNovedadId(Long cursoCargoNovedadId) {
        repository.deleteByCursoCargoNovedadId(cursoCargoNovedadId);
    }
    @Override public CursoCargoNovedad save(CursoCargoNovedad cursoCargoNovedad) {
        return toDomain(repository.save(toEntity(cursoCargoNovedad)));
    }

    private List<CursoCargoNovedad> list(List<CursoCargoNovedadEntity> entities) {
        return entities.stream().map(this::toDomain).toList();
    }
    private CursoCargoNovedad toDomain(CursoCargoNovedadEntity e) {
        if (e == null) return null;
        return CursoCargoNovedad.builder()
                .cursoCargoNovedadId(e.getCursoCargoNovedadId()).cursoId(e.getCursoId())
                .anho(e.getAnho()).mes(e.getMes()).cargoTipoId(e.getCargoTipoId()).legajoId(e.getLegajoId())
                .horasSemanales(e.getHorasSemanales()).horasTotales(e.getHorasTotales())
                .desarraigo(e.getDesarraigo()).alta(e.getAlta()).baja(e.getBaja()).cambio(e.getCambio())
                .solicitud(e.getSolicitud()).autorizado(e.getAutorizado()).rechazado(e.getRechazado())
                .respuesta(e.getRespuesta()).transferido(e.getTransferido())
                .curso(e.getCurso()).cargoTipo(e.getCargoTipo()).persona(e.getPersona())
                .created(e.getCreated()).updated(e.getUpdated()).build();
    }
    private CursoCargoNovedadEntity toEntity(CursoCargoNovedad d) {
        if (d == null) return null;
        CursoCargoNovedadEntity e = new CursoCargoNovedadEntity();
        e.setCursoCargoNovedadId(d.getCursoCargoNovedadId());
        e.setCursoId(d.getCursoId());
        e.setAnho(d.getAnho());
        e.setMes(d.getMes());
        e.setCargoTipoId(d.getCargoTipoId());
        e.setLegajoId(d.getLegajoId());
        e.setHorasSemanales(d.getHorasSemanales());
        e.setHorasTotales(d.getHorasTotales());
        e.setDesarraigo(d.getDesarraigo());
        e.setAlta(d.getAlta());
        e.setBaja(d.getBaja());
        e.setCambio(d.getCambio());
        e.setSolicitud(d.getSolicitud());
        e.setAutorizado(d.getAutorizado());
        e.setRechazado(d.getRechazado());
        e.setRespuesta(d.getRespuesta());
        e.setTransferido(d.getTransferido());
        e.setCurso((um.haberes.core.hexagonal.cursos.curso.infrastructure.persistence.entity.CursoEntity) d.getCurso());
        e.setCargoTipo((um.haberes.core.hexagonal.cursos.cargo_tipo.infrastructure.persistence.entity.CargoTipoEntity) d.getCargoTipo());
        e.setPersona((um.haberes.core.hexagonal.personas.persona.infrastructure.persistence.entity.PersonaEntity) d.getPersona());
        return e;
    }
}
