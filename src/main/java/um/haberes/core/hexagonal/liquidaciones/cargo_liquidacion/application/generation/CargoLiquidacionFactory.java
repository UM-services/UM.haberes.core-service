package um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.generation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoGeneracion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CategoriaLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.ContextoGeneracionCargos;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.EtecAsignacionGeneracion;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.NovedadGeneracion;

final class CargoLiquidacionFactory {
    private static final String SITUACION_ACTIVA = "A";
    private CargoLiquidacionFactory() {}

    static CargoLiquidacion deCargo(ContextoGeneracionCargos contexto, CargoGeneracion cargo) {
        CategoriaLiquidacion categoria = cargo.getCategoria();
        return base(contexto, cargo.getDependenciaId(), categoria, categoria.getBasico(),
                categoria.getEstadoDocente(), cargo.getHorasJornada(), cargo.getJornada(),
                cargo.getPresentismo(), null);
    }
    static CargoLiquidacion deCurso(ContextoGeneracionCargos contexto, CargoLiquidacion.DependenciaDatos dependencia,
                                    CategoriaLiquidacion categoria) {
        return base(contexto, dependencia.getDependenciaId(), categoria, categoria.getBasico(),
                categoria.getEstadoDocente(), BigDecimal.ZERO, 1, 0, dependencia);
    }
    static CargoLiquidacion deNovedadAjusteBasico(ContextoGeneracionCargos contexto, NovedadGeneracion novedad,
                                                  CategoriaLiquidacion categoria) {
        return base(contexto, novedad.getDependenciaId(), categoria, novedad.getImporte(),
                BigDecimal.ZERO, BigDecimal.ZERO, 1, 0, novedad.getDependencia());
    }
    static CargoLiquidacion deEtec(ContextoGeneracionCargos contexto, EtecAsignacionGeneracion asignacion,
                                   CategoriaLiquidacion categoria, BigDecimal valorPunto, BigDecimal montoFijo) {
        BigDecimal bruto = categoria.getPuntos().multiply(valorPunto)
                .add(montoFijo == null ? BigDecimal.ZERO : montoFijo);
        BigDecimal basico = prorratearPorHoras(bruto, asignacion.getHorasCargo(), contexto.horasReferenciaCargo());
        return base(contexto, asignacion.getLegajoId(), asignacion.getDependenciaId(), categoria, basico,
                BigDecimal.ZERO, BigDecimal.ZERO, 1, 0, null);
    }
    private static BigDecimal prorratearPorHoras(BigDecimal importe, BigDecimal horasCargo, BigDecimal horasReferencia) {
        BigDecimal resultado = importe;
        if (horasCargo != null && horasCargo.signum() > 0 && horasReferencia != null && horasReferencia.signum() > 0) {
            resultado = importe.multiply(horasCargo).divide(horasReferencia, 2, RoundingMode.HALF_UP);
        }
        return resultado.setScale(2, RoundingMode.HALF_UP);
    }
    static CargoLiquidacion deEtecHoras(ContextoGeneracionCargos contexto, Long legajoId,
                                        CargoLiquidacion.DependenciaDatos dependencia, CategoriaLiquidacion categoria,
                                        BigDecimal importe) {
        return base(contexto, legajoId, dependencia.getDependenciaId(), categoria, importe,
                BigDecimal.ZERO, BigDecimal.ZERO, 1, 0, dependencia);
    }
    private static CargoLiquidacion base(ContextoGeneracionCargos contexto, Integer dependenciaId,
                                         CategoriaLiquidacion categoria, BigDecimal categoriaBasico,
                                         BigDecimal estadoDocente, BigDecimal horasJornada, int jornada,
                                         int presentismo, CargoLiquidacion.DependenciaDatos dependencia) {
        return base(contexto, contexto.legajoId(), dependenciaId, categoria, categoriaBasico, estadoDocente,
                horasJornada, jornada, presentismo, dependencia);
    }
    private static CargoLiquidacion base(ContextoGeneracionCargos contexto, Long legajoId,
                                         Integer dependenciaId, CategoriaLiquidacion categoria,
                                         BigDecimal categoriaBasico, BigDecimal estadoDocente,
                                         BigDecimal horasJornada, int jornada, int presentismo,
                                         CargoLiquidacion.DependenciaDatos dependencia) {
        return CargoLiquidacion.builder().legajoId(legajoId).anho(contexto.anho()).mes(contexto.mes())
                .dependenciaId(dependenciaId).fechaDesde(contexto.fechaDesde()).fechaHasta(contexto.fechaHasta())
                .categoriaId(categoria.getCategoriaId()).categoriaNombre(categoria.getNombre())
                .categoriaBasico(categoriaBasico).estadoDocente(estadoDocente).horasJornada(horasJornada)
                .jornada(jornada).presentismo(presentismo).situacion(SITUACION_ACTIVA)
                .dependencia(dependencia).categoria(categoria).build();
    }
}
