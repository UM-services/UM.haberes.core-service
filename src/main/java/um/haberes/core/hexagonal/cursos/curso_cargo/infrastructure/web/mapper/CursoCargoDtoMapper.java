package um.haberes.core.hexagonal.cursos.curso_cargo.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CargoTipoResumen;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CategoriaResumen;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoResumen;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.DependenciaResumen;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.DesignacionTipoResumen;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.FacultadResumen;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.GeograficaResumen;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.PersonaResumen;
import um.haberes.core.hexagonal.cursos.curso_cargo.infrastructure.web.dto.*;
import java.util.List;

@Component
public class CursoCargoDtoMapper {
    public CursoCargo toDomain(CursoCargoRequest request) {
        if (request == null) return null;
        CursoCargo.CursoCargoBuilder builder = CursoCargo.builder()
                .cursoId(request.getCursoId()).anho(request.getAnho()).mes(request.getMes())
                .cargoTipoId(request.getCargoTipoId()).legajoId(request.getLegajoId())
                .designacionTipoId(request.getDesignacionTipoId()).categoriaId(request.getCategoriaId())
                .cursoCargoNovedadId(request.getCursoCargoNovedadId());
        if (request.getHorasSemanales() != null) builder.horasSemanales(request.getHorasSemanales());
        if (request.getHorasTotales() != null) builder.horasTotales(request.getHorasTotales());
        if (request.getDesarraigo() != null) builder.desarraigo(request.getDesarraigo());
        return builder.build();
    }

    public CursoCargoResponse toResponse(CursoCargo domain) {
        if (domain == null) return null;
        return CursoCargoResponse.builder().cursoCargoId(domain.getCursoCargoId())
                .cursoId(domain.getCursoId()).anho(domain.getAnho()).mes(domain.getMes())
                .cargoTipoId(domain.getCargoTipoId()).legajoId(domain.getLegajoId())
                .horasSemanales(domain.getHorasSemanales()).horasTotales(domain.getHorasTotales())
                .designacionTipoId(domain.getDesignacionTipoId()).categoriaId(domain.getCategoriaId())
                .desarraigo(domain.getDesarraigo()).cursoCargoNovedadId(domain.getCursoCargoNovedadId())
                .curso(toCurso(domain.getCurso())).cargoTipo(toCargoTipo(domain.getCargoTipo()))
                .persona(toPersona(domain.getPersona()))
                .designacionTipo(toDesignacion(domain.getDesignacionTipo()))
                .categoria(toCategoria(domain.getCategoria())).build();
    }

    private CursoResponse toCurso(CursoResumen c) {
        if (c == null) return null;
        FacultadCursoResponse f = c.getFacultad() == null ? null : FacultadCursoResponse.builder()
                .facultadId(c.getFacultad().getFacultadId()).nombre(c.getFacultad().getNombre())
                .reducido(c.getFacultad().getReducido()).server(c.getFacultad().getServer())
                .backendServer(c.getFacultad().getBackendServer()).backendPort(c.getFacultad().getBackendPort())
                .dbName(c.getFacultad().getDbName()).dsn(c.getFacultad().getDsn()).build();
        GeograficaCursoResponse g = c.getGeografica() == null ? null : GeograficaCursoResponse.builder()
                .geograficaId(c.getGeografica().getGeograficaId()).nombre(c.getGeografica().getNombre())
                .reducido(c.getGeografica().getReducido()).desarraigo(c.getGeografica().getDesarraigo())
                .geograficaIdReemplazo(c.getGeografica().getGeograficaIdReemplazo()).build();
        return CursoResponse.builder().cursoId(c.getCursoId()).nombre(c.getNombre()).facultadId(c.getFacultadId())
                .geograficaId(c.getGeograficaId()).anual(c.getAnual()).semestre1(c.getSemestre1())
                .semestre2(c.getSemestre2()).nivelId(c.getNivelId()).adicionalCargaHoraria(c.getAdicionalCargaHoraria())
                .facultad(f).geografica(g).build();
    }
    private CargoTipoResponse toCargoTipo(CargoTipoResumen c) {
        if (c == null) return null;
        return CargoTipoResponse.builder().cargoTipoId(c.getCargoTipoId()).aCargo(c.getACargo())
                .nombre(c.getNombre()).precedencia(c.getPrecedencia()).build();
    }
    private DesignacionTipoResponse toDesignacion(DesignacionTipoResumen d) {
        if (d == null) return null;
        return DesignacionTipoResponse.builder().designacionTipoId(d.getDesignacionTipoId()).nombre(d.getNombre())
                .horasSemanales(d.getHorasSemanales()).horasTotales(d.getHorasTotales()).simples(d.getSimples()).build();
    }
    private CategoriaResponse toCategoria(CategoriaResumen c) {
        if (c == null) return null;
        return CategoriaResponse.builder().categoriaId(c.getCategoriaId()).nombre(c.getNombre()).basico(c.getBasico())
                .docente(c.getDocente()).noDocente(c.getNoDocente()).liquidaPorHora(c.getLiquidaPorHora())
                .estadoDocente(c.getEstadoDocente()).puntos(c.getPuntos()).etecHoras(c.getEtecHoras()).build();
    }
    private PersonaResponse toPersona(PersonaResumen p) {
        if (p == null) return null;
        DependenciaPersonaResponse d = null;
        if (p.getDependencia() != null) {
            var dep = p.getDependencia();
            FacultadPersonaResponse f = dep.getFacultad() == null ? null : FacultadPersonaResponse.builder()
                    .facultadId(dep.getFacultad().getFacultadId()).nombre(dep.getFacultad().getNombre())
                    .reducido(dep.getFacultad().getReducido()).server(dep.getFacultad().getServer())
                    .backendServer(dep.getFacultad().getBackendServer()).backendPort(dep.getFacultad().getBackendPort())
                    .dbName(dep.getFacultad().getDbName()).dsn(dep.getFacultad().getDsn()).build();
            GeograficaPersonaResponse g = dep.getGeografica() == null ? null : GeograficaPersonaResponse.builder()
                    .geograficaId(dep.getGeografica().getGeograficaId()).nombre(dep.getGeografica().getNombre())
                    .reducido(dep.getGeografica().getReducido()).desarraigo(dep.getGeografica().getDesarraigo())
                    .geograficaIdReemplazo(dep.getGeografica().getGeograficaIdReemplazo()).build();
            d = DependenciaPersonaResponse.builder().dependenciaId(dep.getDependenciaId()).nombre(dep.getNombre())
                    .acronimo(dep.getAcronimo()).facultadId(dep.getFacultadId()).geograficaId(dep.getGeograficaId())
                    .facultad(f).geografica(g).build();
        }
        return PersonaResponse.builder().legajoId(p.getLegajoId()).documento(p.getDocumento()).apellido(p.getApellido())
                .nombre(p.getNombre()).nacimiento(p.getNacimiento()).altaDocente(p.getAltaDocente())
                .ajusteDocente(p.getAjusteDocente()).altaAdministrativa(p.getAltaAdministrativa())
                .ajusteAdministrativo(p.getAjusteAdministrativo()).altaEtec(p.getAltaEtec())
                .estadoCivil(p.getEstadoCivil()).situacionId(p.getSituacionId())
                .reemplazoDesarraigo(p.getReemplazoDesarraigo()).mitadDesarraigo(p.getMitadDesarraigo())
                .cuil(p.getCuil()).posgrado(p.getPosgrado()).estado(p.getEstado()).liquida(p.getLiquida())
                .estadoAfip(p.getEstadoAfip()).dependenciaId(p.getDependenciaId()).dependencia(d).salida(p.getSalida())
                .obraSocial(p.getObraSocial()).actividadAfip(p.getActividadAfip()).localidadAfip(p.getLocalidadAfip())
                .situacionAfip(p.getSituacionAfip()).modeloContratacionAfip(p.getModeloContratacionAfip()).build();
    }
}
