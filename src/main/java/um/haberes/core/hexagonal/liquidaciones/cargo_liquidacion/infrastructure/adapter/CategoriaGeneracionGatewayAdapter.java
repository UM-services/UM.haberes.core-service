package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.infrastructure.adapter;

import java.util.List;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CategoriaLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.CategoriaGeneracionGateway;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriasConPuntosByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriasDocentesUseCase;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriasNoDocentesUseCase;

@Component
@RequiredArgsConstructor
public class CategoriaGeneracionGatewayAdapter implements CategoriaGeneracionGateway {
    private final GetCategoriasConPuntosByPeriodoUseCase porPeriodoUseCase;
    private final GetCategoriasDocentesUseCase docentesUseCase;
    private final GetCategoriasNoDocentesUseCase noDocentesUseCase;

    @Override
    public List<CategoriaLiquidacion> porPeriodo(Integer anho, Integer mes) {
        return porPeriodoUseCase.findAllByPeriodo(anho, mes).stream()
                .map(c -> CategoriaLiquidacion.builder().categoriaId(c.getCategoriaId()).nombre(c.getNombre())
                        .basico(c.getBasico()).docente(c.getDocente()).noDocente(c.getNoDocente())
                        .liquidaPorHora(c.getLiquidaPorHora()).estadoDocente(c.getEstadoDocente())
                        .puntos(c.getPuntos()).etecHoras(c.getEtecHoras()).build())
                .toList();
    }
    @Override
    public List<CategoriaLiquidacion> docentes() {
        return docentesUseCase.getCategoriasDocentes().stream()
                .map(c -> CategoriaLiquidacion.builder().categoriaId(c.getCategoriaId()).nombre(c.getNombre())
                        .basico(c.getBasico()).docente(c.getDocente()).noDocente(c.getNoDocente())
                        .liquidaPorHora(c.getLiquidaPorHora()).estadoDocente(c.getEstadoDocente())
                        .puntos(c.getPuntos()).etecHoras(c.getEtecHoras()).build())
                .toList();
    }
    @Override
    public List<CategoriaLiquidacion> noDocentes() {
        return noDocentesUseCase.getCategoriasNoDocentes().stream()
                .map(c -> CategoriaLiquidacion.builder().categoriaId(c.getCategoriaId()).nombre(c.getNombre())
                        .basico(c.getBasico()).docente(c.getDocente()).noDocente(c.getNoDocente())
                        .liquidaPorHora(c.getLiquidaPorHora()).estadoDocente(c.getEstadoDocente())
                        .puntos(c.getPuntos()).etecHoras(c.getEtecHoras()).build())
                .toList();
    }
}
