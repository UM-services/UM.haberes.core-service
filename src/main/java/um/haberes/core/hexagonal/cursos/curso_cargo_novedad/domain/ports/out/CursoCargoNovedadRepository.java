package um.haberes.core.hexagonal.cursos.curso_cargo_novedad.domain.ports.out;

import java.util.List;
import java.util.Optional;
import um.haberes.core.hexagonal.cursos.curso_cargo_novedad.domain.model.CursoCargoNovedad;

public interface CursoCargoNovedadRepository {
    List<CursoCargoNovedad> findAllByAnhoAndMesAndAutorizadoAndRechazado(Integer anho, Integer mes, Byte autorizado, Byte rechazado);
    List<CursoCargoNovedad> findAllByAnhoAndMesAndAutorizadoAndRechazadoOrderByPersonaCurso(Integer anho, Integer mes, Byte autorizado, Byte rechazado);
    List<CursoCargoNovedad> findAllByAnhoAndMesAndAutorizadoOrderByPersonaCargo(Integer anho, Integer mes, Byte autorizado);
    List<CursoCargoNovedad> findAllByAnhoAndMesAndRechazadoOrderByPersonaCargo(Integer anho, Integer mes, Byte rechazado);
    List<CursoCargoNovedad> findAllByAnhoAndMesAndBajaAndAutorizadoAndRechazadoOrderByPersonaCargo(Integer anho, Integer mes, Byte baja, Byte autorizado, Byte rechazado);
    List<CursoCargoNovedad> findAllByCursoIdAndAnhoAndMesAndAltaAndAutorizadoAndRechazadoOrderByCargo(Long cursoId, Integer anho, Integer mes, Byte alta, Byte autorizado, Byte rechazado);
    List<CursoCargoNovedad> findAllByCursoIdAndAnhoAndMesAndCambioAndAutorizadoAndRechazadoOrderByCargo(Long cursoId, Integer anho, Integer mes, Byte cambio, Byte autorizado, Byte rechazado);
    List<CursoCargoNovedad> findAllByAnhoAndMesAndBajaAndAutorizadoOrderByPersonaCargo(Integer anho, Integer mes, Byte baja, Byte autorizado);
    List<CursoCargoNovedad> findAllByAnhoAndMesAndBajaAndRechazadoOrderByPersonaCargo(Integer anho, Integer mes, Byte baja, Byte rechazado);
    List<CursoCargoNovedad> findAllByCursoIdAndAnhoAndMesAndBajaAndAutorizadoAndRechazadoOrderByCargo(Long cursoId, Integer anho, Integer mes, Byte baja, Byte autorizado, Byte rechazado);
    List<CursoCargoNovedad> findAllByCursoIdAndAnhoAndMesAndAutorizadoAndLegajoId(Long cursoId, Integer anho, Integer mes, Byte autorizado, Long legajoId);
    List<CursoCargoNovedad> findAllByCursoIdAndAnhoAndMesAndRechazadoAndLegajoId(Long cursoId, Integer anho, Integer mes, Byte rechazado, Long legajoId);
    List<CursoCargoNovedad> findAllByCursoIdAndAnhoAndMesAndAutorizadoAndRechazadoAndLegajoId(Long cursoId, Integer anho, Integer mes, Byte autorizado, Byte rechazado, Long legajoId);
    List<CursoCargoNovedad> findAllByCursoFacultadIdAndAnhoAndMes(Integer facultadId, Integer anho, Integer mes);
    List<CursoCargoNovedad> findAllByCursoFacultadIdAndCursoGeograficaIdAndAnhoAndMesAndAltaOrderByCursoNombre(Integer facultadId, Integer geograficaId, Integer anho, Integer mes, Byte alta);
    List<CursoCargoNovedad> findAllByCursoFacultadIdAndCursoGeograficaIdAndAnhoAndMesAndCambioOrderByCursoNombre(Integer facultadId, Integer geograficaId, Integer anho, Integer mes, Byte cambio);
    List<CursoCargoNovedad> findAllByCursoFacultadIdAndCursoGeograficaIdAndAnhoAndMesAndBajaOrderByCursoNombre(Integer facultadId, Integer geograficaId, Integer anho, Integer mes, Byte baja);
    Optional<CursoCargoNovedad> findByCursoCargoNovedadId(Long cursoCargoNovedadId);
    Optional<CursoCargoNovedad> findByLegajoIdAndCursoIdAndAnhoAndMes(Long legajoId, Long cursoId, Integer anho, Integer mes);
    Optional<CursoCargoNovedad> findByCursoIdAndAnhoAndMesAndCargoTipoIdAndLegajoId(Long cursoId, Integer anho, Integer mes, Integer cargoTipoId, Long legajoId);
    void deleteAllByLegajoIdAndCursoIdAndAnhoAndMesAndAutorizadoAndRechazado(Long legajoId, Long cursoId, Integer anho, Integer mes, Byte autorizado, Byte rechazado);
    void deleteByCursoCargoNovedadId(Long cursoCargoNovedadId);
    CursoCargoNovedad save(CursoCargoNovedad cursoCargoNovedad);
}
