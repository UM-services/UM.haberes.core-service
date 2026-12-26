package um.haberes.core.hexagonal.liquidaciones.formulario.infrastructure.web.dto;

import java.util.List;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@EqualsAndHashCode
@ToString
@NoArgsConstructor
public class FormularioAsignacionCargo {
    private List<um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria> categorias = null;
    private List<um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria> categoriasAsignables = null;
    private List<um.haberes.core.hexagonal.personas.dependencia.infrastructure.web.dto.DependenciaResponse> dependencias = null;
    private List<um.haberes.core.hexagonal.facultad.infrastructure.web.dto.FacultadResponse> facultades = null;

    public FormularioAsignacionCargo(
            List<um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria> categorias,
            List<um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria> categoriasAsignables,
            List<um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia> dependencias,
            List<um.haberes.core.hexagonal.facultad.domain.model.Facultad> facultades) {
        this.categorias = categorias;
        this.categoriasAsignables = categoriasAsignables;
        this.dependencias = dependencias == null ? null
                : dependencias.stream().map(FormularioAsignacionCargo::dependencia).toList();
        this.facultades = facultades == null ? null
                : facultades.stream().map(FormularioAsignacionCargo::facultad).toList();
    }

    private static um.haberes.core.hexagonal.personas.dependencia.infrastructure.web.dto.DependenciaResponse dependencia(
            um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia d) {
        if (d == null) return null;
        return um.haberes.core.hexagonal.personas.dependencia.infrastructure.web.dto.DependenciaResponse.builder()
                .dependenciaId(d.getDependenciaId()).nombre(d.getNombre())
                .acronimo(d.getAcronimo()).facultadId(d.getFacultadId()).geograficaId(d.getGeograficaId())
                .facultad(facultadResumen(d.getFacultad())).geografica(geograficaResumen(d.getGeografica())).build();
    }

    private static um.haberes.core.hexagonal.personas.dependencia.infrastructure.web.dto.FacultadDependenciaResponse facultadResumen(
            um.haberes.core.hexagonal.personas.dependencia.domain.model.FacultadResumen f) {
        if (f == null) return null;
        return um.haberes.core.hexagonal.personas.dependencia.infrastructure.web.dto.FacultadDependenciaResponse.builder()
                .facultadId(f.getFacultadId()).nombre(f.getNombre()).reducido(f.getReducido())
                .server(f.getServer()).backendServer(f.getBackendServer()).backendPort(f.getBackendPort())
                .dbName(f.getDbName()).dsn(f.getDsn()).build();
    }

    private static um.haberes.core.hexagonal.personas.dependencia.infrastructure.web.dto.GeograficaDependenciaResponse geograficaResumen(
            um.haberes.core.hexagonal.personas.dependencia.domain.model.GeograficaResumen g) {
        if (g == null) return null;
        return um.haberes.core.hexagonal.personas.dependencia.infrastructure.web.dto.GeograficaDependenciaResponse.builder()
                .geograficaId(g.getGeograficaId()).nombre(g.getNombre()).reducido(g.getReducido())
                .desarraigo(g.getDesarraigo()).geograficaIdReemplazo(g.getGeograficaIdReemplazo()).build();
    }

    private static um.haberes.core.hexagonal.facultad.infrastructure.web.dto.FacultadResponse facultad(
            um.haberes.core.hexagonal.facultad.domain.model.Facultad f) {
        if (f == null) return null;
        return um.haberes.core.hexagonal.facultad.infrastructure.web.dto.FacultadResponse.builder()
                .facultadId(f.getFacultadId()).nombre(f.getNombre()).reducido(f.getReducido())
                .server(f.getServer()).backendServer(f.getBackendServer()).backendPort(f.getBackendPort())
                .dbName(f.getDbName()).dsn(f.getDsn()).build();
    }
}
