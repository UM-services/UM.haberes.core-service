package um.haberes.core.hexagonal.cursos.curso_cargo.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.cursos.cargo_tipo.domain.ports.in.GetCargoTipoByIdUseCase;
import um.haberes.core.hexagonal.cursos.curso.domain.ports.in.GetCursoByIdUseCase;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CargoTipoResumen;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CategoriaResumen;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoResumen;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.DependenciaResumen;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.DesignacionTipoResumen;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.FacultadResumen;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.GeograficaResumen;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.PersonaResumen;
import um.haberes.core.hexagonal.cursos.curso_cargo.infrastructure.persistence.entity.CursoCargoEntity;
import um.haberes.core.hexagonal.cursos.designacion_tipo.domain.ports.in.GetDesignacionTipoByIdUseCase;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriaByCategoriaIdUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByLegajoUseCase;

@Component
@RequiredArgsConstructor
public class CursoCargoMapper {

    private final GetCursoByIdUseCase cursoUseCase;
    private final GetCargoTipoByIdUseCase cargoTipoUseCase;
    private final GetDesignacionTipoByIdUseCase designacionTipoUseCase;
    private final GetCategoriaByCategoriaIdUseCase categoriaUseCase;
    private final GetPersonaByLegajoUseCase personaUseCase;

    public CursoCargoEntity toEntity(CursoCargo domain) {
        if (domain == null) return null;
        CursoCargoEntity entity = new CursoCargoEntity();
        entity.setCursoCargoId(domain.getCursoCargoId());
        entity.setCursoId(domain.getCursoId());
        entity.setAnho(domain.getAnho());
        entity.setMes(domain.getMes());
        entity.setCargoTipoId(domain.getCargoTipoId());
        entity.setLegajoId(domain.getLegajoId());
        entity.setDesignacionTipoId(domain.getDesignacionTipoId());
        entity.setCategoriaId(domain.getCategoriaId());
        entity.setCursoCargoNovedadId(domain.getCursoCargoNovedadId());
        if (domain.getHorasSemanales() != null) entity.setHorasSemanales(domain.getHorasSemanales());
        if (domain.getHorasTotales() != null) entity.setHorasTotales(domain.getHorasTotales());
        if (domain.getDesarraigo() != null) entity.setDesarraigo(domain.getDesarraigo());
        return entity;
    }

    public CursoCargo toDomain(CursoCargoEntity entity) {
        if (entity == null) return null;
        CursoCargo.CursoCargoBuilder builder = CursoCargo.builder()
                .cursoCargoId(entity.getCursoCargoId()).cursoId(entity.getCursoId())
                .anho(entity.getAnho()).mes(entity.getMes()).cargoTipoId(entity.getCargoTipoId())
                .legajoId(entity.getLegajoId()).designacionTipoId(entity.getDesignacionTipoId())
                .categoriaId(entity.getCategoriaId()).cursoCargoNovedadId(entity.getCursoCargoNovedadId());
        var cursoOwner = entity.getCursoId() == null ? null
                : cursoUseCase.getCursoById(entity.getCursoId()).orElse(null);
        if (cursoOwner != null) {
            var f = cursoOwner.getFacultad();
            var g = cursoOwner.getGeografica();
            builder.curso(CursoResumen.builder().cursoId(cursoOwner.getCursoId()).nombre(cursoOwner.getNombre())
                    .facultadId(cursoOwner.getFacultadId()).geograficaId(cursoOwner.getGeograficaId())
                    .anual(cursoOwner.getAnual()).semestre1(cursoOwner.getSemestre1())
                    .semestre2(cursoOwner.getSemestre2()).nivelId(cursoOwner.getNivelId())
                    .adicionalCargaHoraria(cursoOwner.getAdicionalCargaHoraria())
                    .facultad(f == null ? null : FacultadResumen.builder().facultadId(f.getFacultadId())
                            .nombre(f.getNombre()).reducido(f.getReducido()).server(f.getServer())
                            .backendServer(f.getBackendServer()).backendPort(f.getBackendPort())
                            .dbName(f.getDbName()).dsn(f.getDsn()).build())
                    .geografica(g == null ? null : GeograficaResumen.builder().geograficaId(g.getGeograficaId())
                            .nombre(g.getNombre()).reducido(g.getReducido()).desarraigo(g.getDesarraigo())
                            .geograficaIdReemplazo(g.getGeograficaIdReemplazo()).build()).build());
        }
        var cargoTipoOwner = entity.getCargoTipoId() == null ? null
                : cargoTipoUseCase.getCargoTipoById(entity.getCargoTipoId()).orElse(null);
        if (cargoTipoOwner != null) {
            builder.cargoTipo(CargoTipoResumen.builder().cargoTipoId(cargoTipoOwner.getCargoTipoId())
                    .aCargo(cargoTipoOwner.getACargo()).nombre(cargoTipoOwner.getNombre())
                    .precedencia(cargoTipoOwner.getPrecedencia()).build());
        }
        var designacionOwner = entity.getDesignacionTipoId() == null ? null
                : designacionTipoUseCase.getDesignacionTipoById(entity.getDesignacionTipoId()).orElse(null);
        if (designacionOwner != null) {
            builder.designacionTipo(DesignacionTipoResumen.builder().designacionTipoId(designacionOwner.getDesignacionTipoId())
                    .nombre(designacionOwner.getNombre()).horasSemanales(designacionOwner.getHorasSemanales())
                    .horasTotales(designacionOwner.getHorasTotales()).simples(designacionOwner.getSimples()).build());
        }
        var categoriaOwner = entity.getCategoriaId() == null ? null
                : categoriaUseCase.getCategoriaByCategoriaId(entity.getCategoriaId()).orElse(null);
        if (categoriaOwner != null) {
            builder.categoria(CategoriaResumen.builder().categoriaId(categoriaOwner.getCategoriaId())
                    .nombre(categoriaOwner.getNombre()).basico(categoriaOwner.getBasico())
                    .docente(categoriaOwner.getDocente()).noDocente(categoriaOwner.getNoDocente())
                    .liquidaPorHora(categoriaOwner.getLiquidaPorHora()).estadoDocente(categoriaOwner.getEstadoDocente())
                    .puntos(categoriaOwner.getPuntos()).etecHoras(categoriaOwner.getEtecHoras()).build());
        }
        var personaOwner = entity.getLegajoId() == null ? null
                : personaUseCase.getPersonaByLegajo(entity.getLegajoId()).orElse(null);
        if (personaOwner != null) {
            var d = personaOwner.getDependencia();
            DependenciaResumen dependencia = null;
            if (d != null) {
                var f = d.getFacultad(); var g = d.getGeografica();
                dependencia = DependenciaResumen.builder().dependenciaId(d.getDependenciaId()).nombre(d.getNombre())
                        .acronimo(d.getAcronimo()).facultadId(d.getFacultadId()).geograficaId(d.getGeograficaId())
                        .facultad(f == null ? null : FacultadResumen.builder().facultadId(f.getFacultadId())
                                .nombre(f.getNombre()).reducido(f.getReducido()).server(f.getServer())
                                .backendServer(f.getBackendServer()).backendPort(f.getBackendPort())
                                .dbName(f.getDbName()).dsn(f.getDsn()).build())
                        .geografica(g == null ? null : GeograficaResumen.builder().geograficaId(g.getGeograficaId())
                                .nombre(g.getNombre()).reducido(g.getReducido()).desarraigo(g.getDesarraigo())
                                .geograficaIdReemplazo(g.getGeograficaIdReemplazo()).build()).build();
            }
            builder.persona(PersonaResumen.builder().legajoId(personaOwner.getLegajoId())
                    .documento(personaOwner.getDocumento()).apellido(personaOwner.getApellido())
                    .nombre(personaOwner.getNombre()).nacimiento(personaOwner.getNacimiento())
                    .altaDocente(personaOwner.getAltaDocente()).ajusteDocente(personaOwner.getAjusteDocente())
                    .altaAdministrativa(personaOwner.getAltaAdministrativa())
                    .ajusteAdministrativo(personaOwner.getAjusteAdministrativo())
                    .altaEtec(personaOwner.getAltaEtec()).estadoCivil(personaOwner.getEstadoCivil())
                    .situacionId(personaOwner.getSituacionId()).reemplazoDesarraigo(personaOwner.getReemplazoDesarraigo())
                    .mitadDesarraigo(personaOwner.getMitadDesarraigo()).cuil(personaOwner.getCuil())
                    .posgrado(personaOwner.getPosgrado()).estado(personaOwner.getEstado())
                    .liquida(personaOwner.getLiquida()).estadoAfip(personaOwner.getEstadoAfip())
                    .dependenciaId(personaOwner.getDependenciaId()).dependencia(dependencia)
                    .salida(personaOwner.getSalida()).obraSocial(personaOwner.getObraSocial())
                    .actividadAfip(personaOwner.getActividadAfip()).localidadAfip(personaOwner.getLocalidadAfip())
                    .situacionAfip(personaOwner.getSituacionAfip())
                    .modeloContratacionAfip(personaOwner.getModeloContratacionAfip()).build());
        }
        if (entity.getHorasSemanales() != null) builder.horasSemanales(entity.getHorasSemanales());
        if (entity.getHorasTotales() != null) builder.horasTotales(entity.getHorasTotales());
        if (entity.getDesarraigo() != null) builder.desarraigo(entity.getDesarraigo());
        return builder.build();
    }
}
