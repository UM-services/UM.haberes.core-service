package um.haberes.core.hexagonal.cursos.curso_fusion.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.cursos.cargo_tipo.domain.ports.in.GetCargoTipoByIdUseCase;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.CargoTipoResumen;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.CategoriaResumen;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.CursoFusion;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.DependenciaResumen;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.DesignacionTipoResumen;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.FacultadResumen;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.GeograficaResumen;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.PersonaResumen;
import um.haberes.core.hexagonal.cursos.curso_fusion.infrastructure.persistence.entity.CursoFusionEntity;
import um.haberes.core.hexagonal.cursos.designacion_tipo.domain.ports.in.GetDesignacionTipoByIdUseCase;
import um.haberes.core.hexagonal.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.haberes.core.hexagonal.geografica.domain.ports.in.GetGeograficaByIdUseCase;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriaByCategoriaIdUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByLegajoUseCase;

@Component
@RequiredArgsConstructor
public class CursoFusionMapper {
    private final GetCategoriaByCategoriaIdUseCase categoriaUseCase;
    private final GetPersonaByLegajoUseCase personaUseCase;
    private final GetFacultadByIdUseCase facultadUseCase;
    private final GetGeograficaByIdUseCase geograficaUseCase;
    private final GetCargoTipoByIdUseCase cargoTipoUseCase;
    private final GetDesignacionTipoByIdUseCase designacionTipoUseCase;

    public CursoFusionEntity toEntity(CursoFusion domain) {
        if (domain == null) return null;
        CursoFusionEntity entity = new CursoFusionEntity();
        entity.setCursoFusionId(domain.getCursoFusionId());
        entity.setLegajoId(domain.getLegajoId());
        if (domain.getAnho() != null) entity.setAnho(domain.getAnho());
        if (domain.getMes() != null) entity.setMes(domain.getMes());
        entity.setFacultadId(domain.getFacultadId());
        entity.setGeograficaId(domain.getGeograficaId());
        entity.setCargoTipoId(domain.getCargoTipoId());
        entity.setDesignacionTipoId(domain.getDesignacionTipoId());
        if (domain.getAnual() != null) entity.setAnual(domain.getAnual());
        entity.setCategoriaId(domain.getCategoriaId());
        return entity;
    }

    public CursoFusion toDomain(CursoFusionEntity entity) {
        if (entity == null) return null;
        CursoFusion.CursoFusionBuilder builder = CursoFusion.builder()
                .cursoFusionId(entity.getCursoFusionId()).legajoId(entity.getLegajoId())
                .anho(entity.getAnho()).mes(entity.getMes()).facultadId(entity.getFacultadId())
                .geograficaId(entity.getGeograficaId()).cargoTipoId(entity.getCargoTipoId())
                .designacionTipoId(entity.getDesignacionTipoId()).anual(entity.getAnual())
                .categoriaId(entity.getCategoriaId());
        var personaOwner = entity.getLegajoId() == null ? null
                : personaUseCase.getPersonaByLegajo(entity.getLegajoId()).orElse(null);
        if (personaOwner != null) {
            var d = personaOwner.getDependencia();
            DependenciaResumen dependencia = null;
            if (d != null) {
                var df = d.getFacultad(); var dg = d.getGeografica();
                dependencia = DependenciaResumen.builder().dependenciaId(d.getDependenciaId()).nombre(d.getNombre())
                        .acronimo(d.getAcronimo()).facultadId(d.getFacultadId()).geograficaId(d.getGeograficaId())
                        .facultad(df == null ? null : FacultadResumen.builder().facultadId(df.getFacultadId())
                                .nombre(df.getNombre()).reducido(df.getReducido()).server(df.getServer())
                                .backendServer(df.getBackendServer()).backendPort(df.getBackendPort())
                                .dbName(df.getDbName()).dsn(df.getDsn()).build())
                        .geografica(dg == null ? null : GeograficaResumen.builder().geograficaId(dg.getGeograficaId())
                                .nombre(dg.getNombre()).reducido(dg.getReducido()).desarraigo(dg.getDesarraigo())
                                .geograficaIdReemplazo(dg.getGeograficaIdReemplazo()).build()).build();
            }
            builder.persona(PersonaResumen.builder().legajoId(personaOwner.getLegajoId())
                    .documento(personaOwner.getDocumento()).apellido(personaOwner.getApellido()).nombre(personaOwner.getNombre())
                    .nacimiento(personaOwner.getNacimiento()).altaDocente(personaOwner.getAltaDocente())
                    .ajusteDocente(personaOwner.getAjusteDocente()).altaAdministrativa(personaOwner.getAltaAdministrativa())
                    .ajusteAdministrativo(personaOwner.getAjusteAdministrativo()).altaEtec(personaOwner.getAltaEtec())
                    .estadoCivil(personaOwner.getEstadoCivil()).situacionId(personaOwner.getSituacionId())
                    .reemplazoDesarraigo(personaOwner.getReemplazoDesarraigo()).mitadDesarraigo(personaOwner.getMitadDesarraigo())
                    .cuil(personaOwner.getCuil()).posgrado(personaOwner.getPosgrado()).estado(personaOwner.getEstado())
                    .liquida(personaOwner.getLiquida()).estadoAfip(personaOwner.getEstadoAfip())
                    .dependenciaId(personaOwner.getDependenciaId()).dependencia(dependencia).salida(personaOwner.getSalida())
                    .obraSocial(personaOwner.getObraSocial()).actividadAfip(personaOwner.getActividadAfip())
                    .localidadAfip(personaOwner.getLocalidadAfip()).situacionAfip(personaOwner.getSituacionAfip())
                    .modeloContratacionAfip(personaOwner.getModeloContratacionAfip()).build());
        }
        var facultadOwner = entity.getFacultadId() == null ? null
                : facultadUseCase.getById(entity.getFacultadId()).orElse(null);
        if (facultadOwner != null) {
            builder.facultad(FacultadResumen.builder().facultadId(facultadOwner.getFacultadId())
                    .nombre(facultadOwner.getNombre()).reducido(facultadOwner.getReducido())
                    .server(facultadOwner.getServer()).backendServer(facultadOwner.getBackendServer())
                    .backendPort(facultadOwner.getBackendPort()).dbName(facultadOwner.getDbName())
                    .dsn(facultadOwner.getDsn()).build());
        }
        var geoOwner = entity.getGeograficaId() == null ? null
                : geograficaUseCase.getGeograficaById(entity.getGeograficaId()).orElse(null);
        if (geoOwner != null) {
            builder.geografica(GeograficaResumen.builder().geograficaId(geoOwner.getGeograficaId())
                    .nombre(geoOwner.getNombre()).reducido(geoOwner.getReducido()).desarraigo(geoOwner.getDesarraigo())
                    .geograficaIdReemplazo(geoOwner.getGeograficaIdReemplazo()).build());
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
        return builder.build();
    }
}
