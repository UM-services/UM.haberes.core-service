package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.usecases;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.exception.ArchivoAcreditacionException;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.CalculadoraRepartoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.FilaAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.PreparacionAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ProgresoArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.in.PrepararAcreditacionesUseCase;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.LiquidacionAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.NovedadAcreditacionView;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.AcreditacionBancariaGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.ItemAcreditacionGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.LiquidacionArchivoGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.NovedadAcreditacionGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.LegajoBancoView;

/**
 * Réplica de {@code verifyCBU}/{@code verifyCBUall} y
 * {@code calculaImporteAcreditarAll}/{@code calculaImporteAcreditarCuenta} del legacy.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PrepararAcreditacionesUseCaseImpl implements PrepararAcreditacionesUseCase {

    private static final Integer CODIGO_NETO = 99;

    private final AcreditacionBancariaGateway acreditacionCrossSlice;
    private final LiquidacionArchivoGateway liquidacionGateway;
    private final ItemAcreditacionGateway itemGateway;
    private final NovedadAcreditacionGateway novedadGateway;

    @Override
    @Transactional
    public PreparacionAcreditacion prepararPeriodo(Integer anho, Integer mes) {
        return prepararPeriodo(anho, mes, ProgresoArchivoAcreditacionJob.ninguno());
    }

    @Override
    @Transactional
    public PreparacionAcreditacion prepararPeriodo(Integer anho, Integer mes,
            ProgresoArchivoAcreditacionJob progreso) {
        validarPeriodo(anho, mes);
        PreparacionAcreditacion resultado = base(anho, mes);
        List<LiquidacionAcreditacion> liquidaciones = liquidacionGateway.porPeriodo(anho, mes);
        progreso.iniciar(liquidaciones.size());
        int procesados = 0;
        for (LiquidacionAcreditacion liquidacion : liquidaciones) {
            prepararLegajo(liquidacion.getLegajoId(), anho, mes, importeItem(liquidacion.getLegajoId(), anho, mes),
                    resultado);
            procesados++;
            progreso.avanzar(procesados, liquidaciones.size());
        }
        return resultado;
    }

    @Override
    @Transactional
    public PreparacionAcreditacion prepararPorCodigo(Integer anho, Integer mes, Integer codigoId) {
        return prepararPorCodigo(anho, mes, codigoId, ProgresoArchivoAcreditacionJob.ninguno());
    }

    @Override
    @Transactional
    public PreparacionAcreditacion prepararPorCodigo(Integer anho, Integer mes, Integer codigoId,
            ProgresoArchivoAcreditacionJob progreso) {
        validarPeriodo(anho, mes);
        if (codigoId == null || codigoId <= 0) {
            throw new IllegalArgumentException("Debe indicar el código de novedades");
        }
        List<NovedadAcreditacionView> novedades = novedadGateway.porCodigo(codigoId, anho, mes);
        if (novedades.isEmpty()) {
            throw new ArchivoAcreditacionException("Sin novedades para el código " + codigoId + " en el período");
        }
        PreparacionAcreditacion resultado = base(anho, mes);
        Map<Long, BigDecimal> importes = new LinkedHashMap<>();
        for (NovedadAcreditacionView novedad : novedades) {
            importes.put(novedad.legajoId(),
                    novedad.importe() == null ? BigDecimal.ZERO : novedad.importe().abs());
        }
        progreso.iniciar(importes.size());
        int procesados = 0;
        for (Map.Entry<Long, BigDecimal> entrada : importes.entrySet()) {
            prepararLegajo(entrada.getKey(), anho, mes, entrada.getValue(), resultado);
            procesados++;
            progreso.avanzar(procesados, importes.size());
        }
        return resultado;
    }

    @Override
    @Transactional
    public PreparacionAcreditacion prepararLegajo(Long legajoId, Integer anho, Integer mes) {
        validarPeriodo(anho, mes);
        PreparacionAcreditacion resultado = base(anho, mes);
        prepararLegajo(legajoId, anho, mes, importeItem(legajoId, anho, mes), resultado);
        resultado.setFilas(filas(legajoId, anho, mes));
        return resultado;
    }

    private void prepararLegajo(Long legajoId, Integer anho, Integer mes, BigDecimal importeTotal,
            PreparacionAcreditacion resultado) {
        List<LegajoBancoView> filas = verificarCbu(legajoId, anho, mes);
        if (filas.isEmpty()) {
            resultado.getSinCbu().add(legajoId);
            return;
        }
        if (importeTotal == null) {
            resultado.getSinLiquidacion().add(legajoId);
            return;
        }
        calcularYGuardar(filas, importeTotal);
    }

    /**
     * Si el legajo no tiene CBUs en el período, copia los del último período con datos.
     */
    List<LegajoBancoView> verificarCbu(Long legajoId, Integer anho, Integer mes) {
        List<LegajoBancoView> filas = acreditacionCrossSlice.legajosPorPeriodo(legajoId, anho, mes);
        if (!filas.isEmpty()) {
            return filas;
        }
        LegajoBancoView ultimo = acreditacionCrossSlice.buscarUltimoLegajo(legajoId);
        if (ultimo == null) {
            return List.of();
        }
        List<LegajoBancoView> origen = acreditacionCrossSlice.legajosPorPeriodo(legajoId, ultimo.getAnho(),
                ultimo.getMes());
        for (LegajoBancoView fila : origen) {
            acreditacionCrossSlice.agregarLegajo(new LegajoBancoView(null, legajoId, anho, mes, fila.getCbu(),
                    fila.getFijo(), fila.getPorcentaje(), fila.getResto(), BigDecimal.ZERO, null, null));
        }
        return acreditacionCrossSlice.legajosPorPeriodo(legajoId, anho, mes);
    }

    /**
     * Reparte el importe del item 99: primero los fijos (topados al resto), después los porcentajes y,
     * si sobra, el saldo va a la fila marcada con {@code resto = 1}.
     */
    void calcularYGuardar(List<LegajoBancoView> filas, BigDecimal importeTotal) {
        List<FilaAcreditacion> entradas = new ArrayList<>();
        for (LegajoBancoView fila : filas) {
            entradas.add(FilaAcreditacion.builder()
                    .legajoBancoId(fila.getLegajoBancoId())
                    .legajoId(fila.getLegajoId())
                    .cbu(fila.getCbu())
                    .fijo(fila.getFijo())
                    .porcentaje(fila.getPorcentaje())
                    .resto(fila.getResto())
                    .build());
        }
        List<FilaAcreditacion> calculadas = CalculadoraRepartoAcreditacion.calcular(entradas, importeTotal);
        for (int i = 0; i < filas.size(); i++) {
            LegajoBancoView fila = filas.get(i);
            fila.setAcreditado(calculadas.get(i).getAcreditado());
            acreditacionCrossSlice.actualizarLegajo(fila);
        }
    }

    private BigDecimal importeItem(Long legajoId, Integer anho, Integer mes) {
        var importe = itemGateway.importePorUnique(legajoId, anho, mes, CODIGO_NETO);
        if (importe.isEmpty()) {
            log.debug("Sin item {} para legajo {} período {}/{}", CODIGO_NETO, legajoId, mes, anho);
            return null;
        }
        return importe.get();
    }

    private List<FilaAcreditacion> filas(Long legajoId, Integer anho, Integer mes) {
        List<FilaAcreditacion> filas = new ArrayList<>();
        for (LegajoBancoView fila : acreditacionCrossSlice.legajosPorPeriodo(legajoId, anho, mes)) {
            filas.add(FilaAcreditacion.builder()
                    .legajoBancoId(fila.getLegajoBancoId())
                    .legajoId(fila.getLegajoId())
                    .cbu(fila.getCbu())
                    .fijo(fila.getFijo())
                    .porcentaje(fila.getPorcentaje())
                    .resto(fila.getResto())
                    .acreditado(fila.getAcreditado())
                    .apellidoNombre(fila.getPersona() == null ? "" : fila.getPersona().getApellidoNombre())
                    .cuil(fila.getPersona() == null ? null : fila.getPersona().getCuil())
                    .build());
        }
        return filas;
    }

    private static PreparacionAcreditacion base(Integer anho, Integer mes) {
        return PreparacionAcreditacion.builder().anho(anho).mes(mes).build();
    }

    private static void validarPeriodo(Integer anho, Integer mes) {
        if (anho == null || mes == null || mes < 1 || mes > 12) {
            throw new IllegalArgumentException("Período inválido");
        }
    }
}
