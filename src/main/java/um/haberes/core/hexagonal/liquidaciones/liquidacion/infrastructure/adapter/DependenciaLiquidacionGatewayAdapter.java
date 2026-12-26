package um.haberes.core.hexagonal.liquidaciones.liquidacion.infrastructure.adapter;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.DependenciaLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.FacultadLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.GeograficaLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.out.DependenciaLiquidacionGateway;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetDependenciasByIdsUseCase;

@Component
@RequiredArgsConstructor
public class DependenciaLiquidacionGatewayAdapter implements DependenciaLiquidacionGateway {

    private final GetDependenciasByIdsUseCase getDependenciasByIdsUseCase;

    @Override
    public Map<Integer, DependenciaLiquidacion> porIds(Set<Integer> dependenciaIds) {
        Map<Integer, DependenciaLiquidacion> resultado = new LinkedHashMap<>();
        if (dependenciaIds == null || dependenciaIds.isEmpty()) {
            return resultado;
        }
        for (var dependencia : getDependenciasByIdsUseCase.getDependenciasByIds(dependenciaIds)) {
            FacultadLiquidacion facultad = null;
            var f = dependencia.getFacultad();
            if (f != null) {
                facultad = FacultadLiquidacion.builder()
                        .facultadId(f.getFacultadId())
                        .nombre(f.getNombre())
                        .reducido(f.getReducido())
                        .server(f.getServer())
                        .backendServer(f.getBackendServer())
                        .backendPort(f.getBackendPort())
                        .dbName(f.getDbName())
                        .dsn(f.getDsn())
                        .build();
            }
            GeograficaLiquidacion geografica = null;
            var g = dependencia.getGeografica();
            if (g != null) {
                geografica = GeograficaLiquidacion.builder()
                        .geograficaId(g.getGeograficaId())
                        .nombre(g.getNombre())
                        .reducido(g.getReducido())
                        .desarraigo(g.getDesarraigo())
                        .geograficaIdReemplazo(g.getGeograficaIdReemplazo())
                        .build();
            }
            resultado.put(dependencia.getDependenciaId(), DependenciaLiquidacion.builder()
                    .dependenciaId(dependencia.getDependenciaId())
                    .nombre(dependencia.getNombre())
                    .acronimo(dependencia.getAcronimo())
                    .facultadId(dependencia.getFacultadId())
                    .geograficaId(dependencia.getGeograficaId())
                    .facultad(facultad)
                    .geografica(geografica)
                    .build());
        }
        return resultado;
    }
}
