package um.haberes.core.hexagonal.cursos.curso_fusion.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.CargoTipoResumen;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.CategoriaResumen;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.CursoFusion;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.DependenciaResumen;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.DesignacionTipoResumen;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.FacultadResumen;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.GeograficaResumen;
import um.haberes.core.hexagonal.cursos.curso_fusion.domain.model.PersonaResumen;
import um.haberes.core.hexagonal.cursos.curso_fusion.infrastructure.web.dto.*;

@Component
public class CursoFusionDtoMapper {
    public CursoFusion toDomain(CursoFusionRequest request) {
        if (request == null) return null;
        return CursoFusion.builder().legajoId(request.getLegajoId()).anho(request.getAnho()).mes(request.getMes())
                .facultadId(request.getFacultadId()).geograficaId(request.getGeograficaId())
                .cargoTipoId(request.getCargoTipoId()).designacionTipoId(request.getDesignacionTipoId())
                .anual(request.getAnual()).categoriaId(request.getCategoriaId()).build();
    }

    public CursoFusionResponse toResponse(CursoFusion domain) {
        if (domain == null) return null;
        return CursoFusionResponse.builder().cursoFusionId(domain.getCursoFusionId()).legajoId(domain.getLegajoId())
                .anho(domain.getAnho()).mes(domain.getMes()).facultadId(domain.getFacultadId())
                .geograficaId(domain.getGeograficaId()).cargoTipoId(domain.getCargoTipoId())
                .designacionTipoId(domain.getDesignacionTipoId()).anual(domain.getAnual())
                .categoriaId(domain.getCategoriaId()).persona(toPersona(domain.getPersona()))
                .facultad(toFacultad(domain.getFacultad())).geografica(toGeografica(domain.getGeografica()))
                .cargoTipo(toCargoTipo(domain.getCargoTipo())).designacionTipo(toDesignacion(domain.getDesignacionTipo()))
                .categoria(toCategoria(domain.getCategoria())).build();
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
    private FacultadResponse toFacultad(FacultadResumen f) {
        if (f == null) return null;
        return FacultadResponse.builder().facultadId(f.getFacultadId()).nombre(f.getNombre()).reducido(f.getReducido())
                .server(f.getServer()).backendServer(f.getBackendServer()).backendPort(f.getBackendPort())
                .dbName(f.getDbName()).dsn(f.getDsn()).build();
    }
    private GeograficaResponse toGeografica(GeograficaResumen g) {
        if (g == null) return null;
        return GeograficaResponse.builder().geograficaId(g.getGeograficaId()).nombre(g.getNombre())
                .reducido(g.getReducido()).desarraigo(g.getDesarraigo()).geograficaIdReemplazo(g.getGeograficaIdReemplazo()).build();
    }
    private CargoTipoResponse toCargoTipo(CargoTipoResumen c) {
        if (c == null) return null;
        return CargoTipoResponse.builder().cargoTipoId(c.getCargoTipoId()).aCargo(c.getACargo()).nombre(c.getNombre())
                .precedencia(c.getPrecedencia()).build();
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
}
