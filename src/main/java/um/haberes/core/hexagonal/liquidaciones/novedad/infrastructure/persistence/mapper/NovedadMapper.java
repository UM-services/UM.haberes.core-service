package um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.ports.in.GetCodigoByIdUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.AfipConceptoNovedad;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.CodigoNovedad;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.DependenciaNovedad;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.FacultadNovedadResumen;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.GeograficaNovedadResumen;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.Novedad;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.PersonaNovedad;
import um.haberes.core.hexagonal.liquidaciones.novedad.infrastructure.persistence.entity.NovedadEntity;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetDependenciaByIdUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByLegajoUseCase;

@Component
@RequiredArgsConstructor
public class NovedadMapper {

    private final GetPersonaByLegajoUseCase personaUseCase;
    private final GetCodigoByIdUseCase codigoUseCase;
    private final GetDependenciaByIdUseCase dependenciaUseCase;

    public NovedadEntity toEntity(Novedad domain) {
        if (domain == null) {
            return null;
        }
        NovedadEntity entity = new NovedadEntity();
        entity.setNovedadId(domain.getNovedadId());
        entity.setLegajoId(domain.getLegajoId());
        if (domain.getAnho() != null) {
            entity.setAnho(domain.getAnho());
        }
        if (domain.getMes() != null) {
            entity.setMes(domain.getMes());
        }
        entity.setCodigoId(domain.getCodigoId());
        entity.setDependenciaId(domain.getDependenciaId());
        if (domain.getImporte() != null) {
            entity.setImporte(domain.getImporte());
        }
        if (domain.getValue() != null) {
            entity.setValue(domain.getValue());
        }
        entity.setObservaciones(domain.getObservaciones() == null ? "" : domain.getObservaciones());
        entity.setImportado(domain.getImportado());
        entity.setNovedadUploadId(domain.getNovedadUploadId());
        return entity;
    }

    public Novedad toDomain(NovedadEntity entity) {
        if (entity == null) {
            return null;
        }
        var personaOwner = entity.getLegajoId() == null ? null
                : personaUseCase.getPersonaByLegajo(entity.getLegajoId()).orElse(null);
        var codigoOwner = entity.getCodigoId() == null ? null
                : codigoUseCase.getCodigoById(entity.getCodigoId()).orElse(null);
        var dependenciaOwner = entity.getDependenciaId() == null ? null
                : dependenciaUseCase.getDependenciaById(entity.getDependenciaId()).orElse(null);
        Novedad.NovedadBuilder builder = Novedad.builder()
                .novedadId(entity.getNovedadId())
                .legajoId(entity.getLegajoId())
                .anho(entity.getAnho())
                .mes(entity.getMes())
                .codigoId(entity.getCodigoId())
                .dependenciaId(entity.getDependenciaId())
                .persona(toPersona(personaOwner))
                .codigo(toCodigo(codigoOwner))
                .dependencia(toDependencia(dependenciaOwner))
                .observaciones(entity.getObservaciones())
                .importado(entity.getImportado())
                .novedadUploadId(entity.getNovedadUploadId());
        if (entity.getImporte() != null) {
            builder.importe(entity.getImporte());
        }
        if (entity.getValue() != null) {
            builder.value(entity.getValue());
        }
        return builder.build();
    }

    private PersonaNovedad toPersona(Object persona) {
        if (persona == null) {
            return null;
        }
        var p = (um.haberes.core.hexagonal.personas.persona.domain.model.Persona) persona;
        var d = p.getDependencia();
        DependenciaNovedad dependencia = null;
        if (d != null) {
            var f = d.getFacultad();
            var g = d.getGeografica();
            dependencia = DependenciaNovedad.builder()
                    .dependenciaId(d.getDependenciaId()).nombre(d.getNombre()).acronimo(d.getAcronimo())
                    .facultadId(d.getFacultadId()).geograficaId(d.getGeograficaId())
                    .facultad(f == null ? null : FacultadNovedadResumen.builder()
                            .facultadId(f.getFacultadId()).nombre(f.getNombre()).reducido(f.getReducido())
                            .server(f.getServer()).backendServer(f.getBackendServer())
                            .backendPort(f.getBackendPort()).dbName(f.getDbName()).dsn(f.getDsn()).build())
                    .geografica(g == null ? null : GeograficaNovedadResumen.builder()
                            .geograficaId(g.getGeograficaId()).nombre(g.getNombre()).reducido(g.getReducido())
                            .desarraigo(g.getDesarraigo()).geograficaIdReemplazo(g.getGeograficaIdReemplazo()).build())
                    .build();
        }
        return PersonaNovedad.builder()
                .legajoId(p.getLegajoId()).documento(p.getDocumento())
                .apellido(p.getApellido()).nombre(p.getNombre()).nacimiento(p.getNacimiento())
                .altaDocente(p.getAltaDocente()).ajusteDocente(p.getAjusteDocente())
                .altaAdministrativa(p.getAltaAdministrativa()).ajusteAdministrativo(p.getAjusteAdministrativo())
                .altaEtec(p.getAltaEtec()).estadoCivil(p.getEstadoCivil()).situacionId(p.getSituacionId())
                .reemplazoDesarraigo(p.getReemplazoDesarraigo()).mitadDesarraigo(p.getMitadDesarraigo())
                .cuil(p.getCuil()).posgrado(p.getPosgrado()).estado(p.getEstado()).liquida(p.getLiquida())
                .estadoAfip(p.getEstadoAfip()).dependenciaId(p.getDependenciaId()).dependencia(dependencia)
                .salida(p.getSalida()).obraSocial(p.getObraSocial()).actividadAfip(p.getActividadAfip())
                .localidadAfip(p.getLocalidadAfip()).situacionAfip(p.getSituacionAfip())
                .modeloContratacionAfip(p.getModeloContratacionAfip()).build();
    }

    private CodigoNovedad toCodigo(Object codigo) {
        if (codigo == null) {
            return null;
        }
        var c = (um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.Codigo) codigo;
        var a1 = c.getAfipConceptoSueldoPrimerSemestre();
        var a2 = c.getAfipConceptoSueldoSegundoSemestre();
        return CodigoNovedad.builder()
                .codigoId(c.getCodigoId()).nombre(c.getNombre()).docente(c.getDocente())
                .noDocente(c.getNoDocente()).transferible(c.getTransferible())
                .afipConceptoSueldoIdPrimerSemestre(c.getAfipConceptoSueldoIdPrimerSemestre())
                .afipConceptoSueldoIdSegundoSemestre(c.getAfipConceptoSueldoIdSegundoSemestre())
                .afipConceptoSueldoPrimerSemestre(a1 == null ? null : AfipConceptoNovedad.builder()
                        .afipConceptoSueldoId(a1.getAfipConceptoSueldoId())
                        .descripcion(a1.getDescripcion()).asignado(a1.getAsignado()).build())
                .afipConceptoSueldoSegundoSemestre(a2 == null ? null : AfipConceptoNovedad.builder()
                        .afipConceptoSueldoId(a2.getAfipConceptoSueldoId())
                        .descripcion(a2.getDescripcion()).asignado(a2.getAsignado()).build())
                .build();
    }

    private DependenciaNovedad toDependencia(Object dependencia) {
        if (dependencia == null) {
            return null;
        }
        var d = (um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia) dependencia;
        var f = d.getFacultad();
        var g = d.getGeografica();
        return DependenciaNovedad.builder()
                .dependenciaId(d.getDependenciaId()).nombre(d.getNombre()).acronimo(d.getAcronimo())
                .facultadId(d.getFacultadId()).geograficaId(d.getGeograficaId())
                .facultad(f == null ? null : FacultadNovedadResumen.builder()
                        .facultadId(f.getFacultadId()).nombre(f.getNombre()).reducido(f.getReducido())
                        .server(f.getServer()).backendServer(f.getBackendServer())
                        .backendPort(f.getBackendPort()).dbName(f.getDbName()).dsn(f.getDsn()).build())
                .geografica(g == null ? null : GeograficaNovedadResumen.builder()
                        .geograficaId(g.getGeograficaId()).nombre(g.getNombre()).reducido(g.getReducido())
                        .desarraigo(g.getDesarraigo()).geograficaIdReemplazo(g.getGeograficaIdReemplazo()).build())
                .build();
    }
}
