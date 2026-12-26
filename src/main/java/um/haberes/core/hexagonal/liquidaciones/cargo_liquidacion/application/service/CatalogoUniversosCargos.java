package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CategoriaLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.UniversoCargos;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.CategoriaGeneracionGateway;

@Component
@RequiredArgsConstructor
public class CatalogoUniversosCargos {
    private static final byte ACTIVO = 1;
    private final CategoriaGeneracionGateway categoriaGateway;

    public static boolean esCategoriaEtec(CategoriaLiquidacion categoria) {
        return esCategoriaHorasEtec(categoria)
                || (categoria != null && categoria.getPuntos() != null
                        && categoria.getPuntos().compareTo(BigDecimal.ZERO) > 0);
    }
    public static boolean esCategoriaHorasEtec(CategoriaLiquidacion categoria) {
        return categoria != null && Byte.valueOf(ACTIVO).equals(categoria.getEtecHoras());
    }
    public List<Integer> categoriaIds(Set<UniversoCargos> universos, List<Integer> categoriasAdicionales,
                                      Integer anho, Integer mes) {
        List<CategoriaLiquidacion> categorias = categoriaGateway.porPeriodo(anho, mes);
        List<Integer> ids = new ArrayList<>(universos.stream()
                .flatMap(universo -> categoriaIds(categorias, universo).stream()).toList());
        if (categoriasAdicionales != null) ids.addAll(categoriasAdicionales);
        return ids.stream().distinct().toList();
    }
    public List<Integer> categoriaIds(UniversoCargos universo, Integer anho, Integer mes) {
        return categoriaIds(categoriaGateway.porPeriodo(anho, mes), universo);
    }
    private List<Integer> categoriaIds(List<CategoriaLiquidacion> categorias, UniversoCargos universo) {
        return switch (universo) {
            case DOCENTE -> ids(categorias.stream()
                    .filter(categoria -> Byte.valueOf(ACTIVO).equals(categoria.getDocente()))
                    .filter(categoria -> !esCategoriaEtec(categoria)).toList());
            case NO_DOCENTE -> ids(categorias.stream()
                    .filter(categoria -> Byte.valueOf(ACTIVO).equals(categoria.getNoDocente()))
                    .filter(categoria -> !esCategoriaEtec(categoria)).toList());
            case ETEC -> ids(categorias.stream().filter(CatalogoUniversosCargos::esCategoriaEtec).toList());
        };
    }
    private List<Integer> ids(List<CategoriaLiquidacion> categorias) {
        return categorias.stream().map(CategoriaLiquidacion::getCategoriaId)
                .filter(id -> id != null).toList();
    }
}
