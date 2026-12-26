package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.generation;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.exception.CargoLiquidacionException;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.service.CatalogoUniversosCargos;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CategoriaLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.ContextoGeneracionCargos;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CursoCargoGeneracion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.EscalaHoraGeneracion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.UniversoCargos;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.GeneracionCargosDatosPort;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.out.GeneradorCargosLiquidacion;

@Component
@Order(70)
@RequiredArgsConstructor
public class GeneradorCargosEtecHoras implements GeneradorCargosLiquidacion {
    static final Integer FACULTAD_ETEC = 15;
    private final GeneracionCargosDatosPort datos;
    @Override public UniversoCargos universo() { return UniversoCargos.ETEC; }
    @Override public List<CargoLiquidacion> cargos(ContextoGeneracionCargos contexto) {
        List<EscalaHoraGeneracion> escala = datos.escalasHoraEtec(contexto.anho(), contexto.mes());
        if (escala.isEmpty()) return List.of();
        Map<Long, Map<Integer, BigDecimal>> horas = porLegajoYSede(
                contexto.legajoId() == null ? datos.cursosCargoPeriodo(contexto.anho(), contexto.mes())
                        : datos.cursosCargo(contexto.legajoId(), contexto.anho(), contexto.mes()), contexto.legajoId());
        if (horas.isEmpty()) return List.of();
        Map<Integer, CategoriaLiquidacion> categorias = new HashMap<>();
        List<CargoLiquidacion> cargos = new ArrayList<>();
        horas.forEach((legajoId, sedes) -> sedes.forEach((geograficaId, cantidad) -> {
            if (cantidad.compareTo(BigDecimal.ZERO) <= 0) return;
            EscalaHoraGeneracion tramo = tramo(escala, cantidad, legajoId, geograficaId, contexto);
            CategoriaLiquidacion categoria = categorias.computeIfAbsent(tramo.getCategoriaId(), id -> categoria(tramo, contexto));
            cargos.add(CargoLiquidacionFactory.deEtecHoras(contexto, legajoId, dependencia(contexto, geograficaId), categoria, tramo.importe(cantidad)));
        }));
        return cargos;
    }
    private Map<Long, Map<Integer, BigDecimal>> porLegajoYSede(List<CursoCargoGeneracion> cursos, Long legajoId) {
        Map<Long, Map<Integer, BigDecimal>> horas = new TreeMap<>();
        if (cursos == null) return horas;
        for (CursoCargoGeneracion cursoCargo : cursos) {
            if (cursoCargo.getFacultadId() == null || !FACULTAD_ETEC.equals(cursoCargo.getFacultadId())) continue;
            Long legajo = legajoId == null ? cursoCargo.getLegajoId() : legajoId;
            if (legajo == null) throw new CargoLiquidacionException("Un curso ETEC del período no tiene legajo asignado");
            if (cursoCargo.getGeograficaId() == null) throw new CargoLiquidacionException("El curso " + cursoCargo.getCursoId() + " de la ETEC no tiene geográfica");
            BigDecimal cantidad = cursoCargo.getHorasSemanales() == null ? BigDecimal.ZERO : cursoCargo.getHorasSemanales();
            horas.computeIfAbsent(legajo, clave -> new TreeMap<>()).merge(cursoCargo.getGeograficaId(), cantidad, BigDecimal::add);
        }
        return horas;
    }
    private CategoriaLiquidacion categoria(EscalaHoraGeneracion tramo, ContextoGeneracionCargos contexto) {
        CategoriaLiquidacion categoria = datos.categoria(tramo.getCategoriaId(), contexto.anho(), contexto.mes());
        if (categoria == null) throw new CargoLiquidacionException("No existe la categoría " + tramo.getCategoriaId()
                + " del tramo de horas ETEC del período " + contexto.anho() + "/" + contexto.mes());
        if (!CatalogoUniversosCargos.esCategoriaHorasEtec(categoria))
            throw new CargoLiquidacionException("La categoría " + categoria.getCategoriaId() + " (" + categoria.getNombre()
                    + ") del tramo que empieza en " + tramo.getHorasDesde().stripTrailingZeros().toPlainString() + " hora(s) no está marcada como horas ETEC");
        return categoria;
    }
    private EscalaHoraGeneracion tramo(List<EscalaHoraGeneracion> escala, BigDecimal horas, Long legajoId,
                                       Integer geograficaId, ContextoGeneracionCargos contexto) {
        return escala.stream().filter(tramo -> tramo.contiene(horas)).findFirst()
                .orElseThrow(() -> new CargoLiquidacionException("Las " + horas.stripTrailingZeros().toPlainString()
                        + " horas semanales del legajo " + legajoId + " en la sede " + geograficaId
                        + " no caen en ningún tramo de la escala de horas ETEC del período " + contexto.anho() + "/" + contexto.mes()));
    }
    private CargoLiquidacion.DependenciaDatos dependencia(ContextoGeneracionCargos contexto, Integer geograficaId) {
        var dependencia = contexto.dependenciasPorSede().get(FACULTAD_ETEC + "." + geograficaId);
        if (dependencia == null) throw new CargoLiquidacionException("No existe la dependencia de la facultad " + FACULTAD_ETEC + " y geográfica " + geograficaId);
        return dependencia;
    }
}
