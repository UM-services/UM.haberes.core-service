package um.haberes.core.hexagonal.cursos.curso_cargo_novedad.application.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.haberes.core.hexagonal.cursos.curso_cargo_novedad.application.exception.CursoCargoNovedadException;
import um.haberes.core.hexagonal.cursos.curso_cargo_novedad.domain.model.CursoCargoNovedad;
import um.haberes.core.hexagonal.cursos.curso_cargo_novedad.domain.ports.out.CursoCargoNovedadRepository;
import um.haberes.core.util.Jsonifier;

@Service
@Slf4j
@RequiredArgsConstructor
public class CursoCargoNovedadService {
    private final CursoCargoNovedadRepository repository;

    public List<CursoCargoNovedad> findAllPendientes(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMesAndAutorizadoAndRechazado(anho, mes, (byte) 0, (byte) 0);
    }

    public List<CursoCargoNovedad> findAllByPeriodo(Integer anho, Integer mes) {
        var novedades = new ArrayList<CursoCargoNovedad>();
        novedades.addAll(repository.findAllByAnhoAndMesAndAutorizadoAndRechazadoOrderByPersonaCurso(anho, mes, (byte) 0, (byte) 0));
        novedades.addAll(repository.findAllByAnhoAndMesAndAutorizadoOrderByPersonaCargo(anho, mes, (byte) 1));
        novedades.addAll(repository.findAllByAnhoAndMesAndRechazadoOrderByPersonaCargo(anho, mes, (byte) 1));
        log.debug("Novedades del período {}/{} -> {}", mes, anho, novedades.size());
        return novedades;
    }

    public List<CursoCargoNovedad> findAllPendientesAlta(Integer anho, Integer mes) {
        var pendientesAlta = repository.findAllByAnhoAndMesAndAutorizadoAndRechazadoOrderByPersonaCurso(anho, mes, (byte) 0, (byte) 0)
                .stream().filter(cargo -> cargo.getAlta() == 1 || cargo.getCambio() == 1).collect(Collectors.toList());
        log.debug("pendientesAlta -> {}", Jsonifier.builder(pendientesAlta).build());
        return pendientesAlta;
    }

    public List<CursoCargoNovedad> findAllCursoPendientesAlta(Long cursoId, Integer anho, Integer mes) {
        return Stream.concat(
                repository.findAllByCursoIdAndAnhoAndMesAndAltaAndAutorizadoAndRechazadoOrderByCargo(cursoId, anho, mes, (byte) 1, (byte) 0, (byte) 0).stream(),
                repository.findAllByCursoIdAndAnhoAndMesAndCambioAndAutorizadoAndRechazadoOrderByCargo(cursoId, anho, mes, (byte) 1, (byte) 0, (byte) 0).stream())
                .collect(Collectors.toList());
    }

    public List<CursoCargoNovedad> findAllAutorizadosAlta(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMesAndAutorizadoOrderByPersonaCargo(anho, mes, (byte) 1)
                .stream().filter(cargo -> cargo.getAlta() == 1 || cargo.getCambio() == 1).collect(Collectors.toList());
    }

    public List<CursoCargoNovedad> findAllRechazadosAlta(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMesAndRechazadoOrderByPersonaCargo(anho, mes, (byte) 1)
                .stream().filter(cargo -> cargo.getAlta() == 1 || cargo.getCambio() == 1).collect(Collectors.toList());
    }

    public List<CursoCargoNovedad> findAllPendientesBaja(Integer anho, Integer mes) {
        var pendientesBaja = repository.findAllByAnhoAndMesAndBajaAndAutorizadoAndRechazadoOrderByPersonaCargo(anho, mes, (byte) 1, (byte) 0, (byte) 0);
        log.debug("pendientesBaja -> {}", Jsonifier.builder(pendientesBaja).build());
        return pendientesBaja;
    }

    public List<CursoCargoNovedad> findAllCursoPendientesBaja(Long cursoId, Integer anho, Integer mes) {
        return repository.findAllByCursoIdAndAnhoAndMesAndBajaAndAutorizadoAndRechazadoOrderByCargo(cursoId, anho, mes, (byte) 1, (byte) 0, (byte) 0);
    }

    public List<CursoCargoNovedad> findAllAutorizadosBaja(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMesAndBajaAndAutorizadoOrderByPersonaCargo(anho, mes, (byte) 1, (byte) 1);
    }

    public List<CursoCargoNovedad> findAllRechazadosBaja(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMesAndBajaAndRechazadoOrderByPersonaCargo(anho, mes, (byte) 1, (byte) 1);
    }

    public List<CursoCargoNovedad> findAllAutorizadosLegajo(Long legajoId, Long cursoId, Integer anho, Integer mes) {
        return repository.findAllByCursoIdAndAnhoAndMesAndAutorizadoAndLegajoId(cursoId, anho, mes, (byte) 1, legajoId);
    }

    public List<CursoCargoNovedad> findAllRechazadosLegajo(Long legajoId, Long cursoId, Integer anho, Integer mes) {
        return repository.findAllByCursoIdAndAnhoAndMesAndRechazadoAndLegajoId(cursoId, anho, mes, (byte) 1, legajoId);
    }

    public List<CursoCargoNovedad> findAllPendientesLegajo(Long legajoId, Long cursoId, Integer anho, Integer mes) {
        var pendientesLegajo = repository.findAllByCursoIdAndAnhoAndMesAndAutorizadoAndRechazadoAndLegajoId(cursoId, anho, mes, (byte) 0, (byte) 0, legajoId);
        log.debug("pendientesLegajo -> {}", Jsonifier.builder(pendientesLegajo).build());
        return pendientesLegajo;
    }

    public List<CursoCargoNovedad> findAllByFacultad(Integer facultadId, Integer anho, Integer mes) {
        return repository.findAllByCursoFacultadIdAndAnhoAndMes(facultadId, anho, mes);
    }

    public List<CursoCargoNovedad> findAllByFacultadAndGeograficaAndAlta(Integer facultadId, Integer geograficaId, Integer anho, Integer mes) {
        return repository.findAllByCursoFacultadIdAndCursoGeograficaIdAndAnhoAndMesAndAltaOrderByCursoNombre(facultadId, geograficaId, anho, mes, (byte) 1);
    }

    public List<CursoCargoNovedad> findAllByFacultadAndGeograficaAndCambio(Integer facultadId, Integer geograficaId, Integer anho, Integer mes) {
        return repository.findAllByCursoFacultadIdAndCursoGeograficaIdAndAnhoAndMesAndCambioOrderByCursoNombre(facultadId, geograficaId, anho, mes, (byte) 1);
    }

    public List<CursoCargoNovedad> findAllByFacultadAndGeograficaAndBaja(Integer facultadId, Integer geograficaId, Integer anho, Integer mes) {
        return repository.findAllByCursoFacultadIdAndCursoGeograficaIdAndAnhoAndMesAndBajaOrderByCursoNombre(facultadId, geograficaId, anho, mes, (byte) 1);
    }

    public CursoCargoNovedad findByCursoCargoNovedadId(Long cursoCargoNovedadId) {
        var cursoCargoNovedad = repository.findByCursoCargoNovedadId(cursoCargoNovedadId)
                .orElseThrow(() -> new CursoCargoNovedadException(cursoCargoNovedadId));
        log.debug("CursoCargoNovedadEntity -> {}", cursoCargoNovedad.jsonify());
        return cursoCargoNovedad;
    }

    public CursoCargoNovedad findByLegajo(Long legajoId, Long cursoId, Integer anho, Integer mes) {
        var cursoCargoNovedad = repository.findByLegajoIdAndCursoIdAndAnhoAndMes(legajoId, cursoId, anho, mes)
                .orElseThrow(() -> new CursoCargoNovedadException(legajoId, cursoId, anho, mes));
        log.debug("CursoCargoNovedadEntity -> {}", cursoCargoNovedad.jsonify());
        return cursoCargoNovedad;
    }

    public CursoCargoNovedad findByUnique(Long cursoId, Integer anho, Integer mes, Integer cargoTipoId, Long legajoId) {
        var cursoCargoNovedad = repository.findByCursoIdAndAnhoAndMesAndCargoTipoIdAndLegajoId(cursoId, anho, mes, cargoTipoId, legajoId)
                .orElseThrow(() -> new CursoCargoNovedadException(cursoId, anho, mes, cargoTipoId, legajoId));
        log.debug("CursoCargoNovedadEntity -> {}", cursoCargoNovedad.jsonify());
        return cursoCargoNovedad;
    }

    public CursoCargoNovedad add(CursoCargoNovedad cursoCargoNovedad) {
        if (cursoCargoNovedad.getRespuesta() == null) {
            cursoCargoNovedad.setRespuesta("");
        }
        log.debug("CursoCargoNovedadEntity (before) -> {}", cursoCargoNovedad.jsonify());
        cursoCargoNovedad = repository.save(cursoCargoNovedad);
        log.debug("CursoCargoNovedadEntity (after) -> {}", cursoCargoNovedad.jsonify());
        return cursoCargoNovedad;
    }

    public CursoCargoNovedad update(CursoCargoNovedad newCursoCargoNovedad, Long cursoCargoNovedadId) {
        return repository.findByCursoCargoNovedadId(cursoCargoNovedadId).map(cursoCargoNovedad -> {
            CursoCargoNovedad actualizado = CursoCargoNovedad.builder()
                    .cursoCargoNovedadId(cursoCargoNovedadId)
                    .cursoId(newCursoCargoNovedad.getCursoId()).anho(newCursoCargoNovedad.getAnho()).mes(newCursoCargoNovedad.getMes())
                    .cargoTipoId(newCursoCargoNovedad.getCargoTipoId()).legajoId(newCursoCargoNovedad.getLegajoId())
                    .horasSemanales(newCursoCargoNovedad.getHorasSemanales()).horasTotales(newCursoCargoNovedad.getHorasTotales())
                    .desarraigo(newCursoCargoNovedad.getDesarraigo()).alta(newCursoCargoNovedad.getAlta())
                    .baja(newCursoCargoNovedad.getBaja()).cambio(newCursoCargoNovedad.getCambio())
                    .solicitud(newCursoCargoNovedad.getSolicitud()).autorizado(newCursoCargoNovedad.getAutorizado())
                    .rechazado(newCursoCargoNovedad.getRechazado()).respuesta(newCursoCargoNovedad.getRespuesta())
                    .transferido(newCursoCargoNovedad.getTransferido()).curso(newCursoCargoNovedad.getCurso())
                    .cargoTipo(newCursoCargoNovedad.getCargoTipo()).persona(newCursoCargoNovedad.getPersona())
                    .build();
            return repository.save(actualizado);
        }).orElseThrow(() -> new CursoCargoNovedadException(cursoCargoNovedadId));
    }

    @Transactional
    public void deleteAllByLegajoPendiente(Long legajoId, Long cursoId, Integer anho, Integer mes) {
        repository.deleteAllByLegajoIdAndCursoIdAndAnhoAndMesAndAutorizadoAndRechazado(legajoId, cursoId, anho, mes, (byte) 0, (byte) 0);
    }

    @Transactional
    public void delete(Long cursoCargoNovedadId) {
        repository.deleteByCursoCargoNovedadId(cursoCargoNovedadId);
    }
}
