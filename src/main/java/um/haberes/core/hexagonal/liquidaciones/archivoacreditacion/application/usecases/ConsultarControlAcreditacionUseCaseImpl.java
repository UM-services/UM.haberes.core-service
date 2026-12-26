package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.usecases;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.springframework.stereotype.Component;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.exception.ArchivoAcreditacionException;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.BancoArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.CalculadoraRepartoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ControlAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ControlAcreditacionFiltro;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.EstadoArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.FilaAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ValidadorAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.in.ConsultarControlAcreditacionUseCase;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.ArchivoAcreditacionJobRepository;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.ItemAcreditacionGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.LiquidacionArchivoGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.NovedadAcreditacionGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ItemAcreditacionView;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.NovedadAcreditacionView;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.PersonaAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.PersonaAcreditacionGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.AcreditacionBancariaGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ExcluidoView;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.LegajoBancoView;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.LiquidacionAcreditacion;

/**
 * Control de cobertura de los archivos de acreditación. Es solo lectura: no prepara ni
 * modifica legajo_banco, liquidaciones ni jobs. Simula la copia de CBU del último período
 * exactamente como lo hace {@link PrepararAcreditacionesUseCaseImpl#verificarCbu} para que
 * el usuario vea los faltantes reales antes o después de generar.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ConsultarControlAcreditacionUseCaseImpl implements ConsultarControlAcreditacionUseCase {

    private static final Integer CODIGO_NETO = 99;

    private final ItemAcreditacionGateway itemGateway;
    private final LiquidacionArchivoGateway liquidacionGateway;
    private final NovedadAcreditacionGateway novedadGateway;
    private final PersonaAcreditacionGateway personaAcreditacionGateway;
    private final AcreditacionBancariaGateway acreditacionCrossSlice;
    private final ArchivoAcreditacionJobRepository jobRepository;

    @Override
    @Transactional(readOnly = true)
    public ControlAcreditacion consultar(ControlAcreditacionFiltro filtro) {
        validar(filtro);
        Integer anho = filtro.getAnho();
        Integer mes = filtro.getMes();
        LocalDate fechaPago = filtro.getFechaPago();
        String salida = normalizarSalida(filtro.getSalida());
        int dependenciaId = nvl(filtro.getDependenciaId());
        int codigoId = nvl(filtro.getCodigoId());

        Map<Long, BigDecimal> importesPorLegajo = cargarUniverso(anho, mes, codigoId);
        Map<Long, LiquidacionAcreditacion> liquidaciones = new LinkedHashMap<>();
        for (LiquidacionAcreditacion liquidacion : safeList(liquidacionGateway.porPeriodo(anho, mes))) {
            if (liquidacion != null && liquidacion.getLegajoId() != null) {
                liquidaciones.putIfAbsent(liquidacion.getLegajoId(), liquidacion);
            }
        }
        aplicarFiltros(importesPorLegajo, liquidaciones, salida, dependenciaId);

        List<Long> legajoIds = new ArrayList<>(importesPorLegajo.keySet());
        Map<Long, PersonaAcreditacion> personas = new HashMap<>();
        if (!legajoIds.isEmpty()) {
            for (PersonaAcreditacion persona : safeList(personaAcreditacionGateway.porLegajos(legajoIds))) {
                if (persona != null && persona.legajoId() != null) {
                    personas.put(persona.legajoId(), persona);
                }
            }
        }
        Set<Long> excluidos = new HashSet<>();
        for (ExcluidoView excluido : safeList(acreditacionCrossSlice.excluidosPorPeriodo(anho, mes))) {
            if (excluido != null && excluido.legajoId() != null) {
                excluidos.add(excluido.legajoId());
            }
        }
        Map<Long, List<LegajoBancoView>> filasPorLegajo = new HashMap<>();
        if (!legajoIds.isEmpty()) {
            List<LegajoBancoView> filas = new ArrayList<>(safeList(
                    acreditacionCrossSlice.legajosPorLegajoIdsYPeriodo(legajoIds, anho, mes)));
            filas.sort(Comparator.comparing(LegajoBancoView::getLegajoBancoId,
                    Comparator.nullsLast(Comparator.naturalOrder())));
            for (LegajoBancoView fila : filas) {
                if (fila != null && fila.getLegajoId() != null) {
                    filasPorLegajo.computeIfAbsent(fila.getLegajoId(), k -> new ArrayList<>()).add(fila);
                }
            }
        }

        List<Long> legajosSinFilaPeriodo = legajoIds.stream()
                .filter(id -> filasPorLegajo.get(id) == null || filasPorLegajo.get(id).isEmpty())
                .toList();
        Map<Long, List<LegajoBancoView>> historialPorLegajo = new HashMap<>();
        if (!legajosSinFilaPeriodo.isEmpty()) {
            for (LegajoBancoView fila : safeList(
                    acreditacionCrossSlice.historialBasicoPorLegajos(legajosSinFilaPeriodo))) {
                if (fila != null && fila.getLegajoId() != null) {
                    historialPorLegajo.computeIfAbsent(fila.getLegajoId(), k -> new ArrayList<>()).add(fila);
                }
            }
        }

        BigDecimal totalGeneralImporte = BigDecimal.ZERO;
        BigDecimal totalExcluidoImporte = BigDecimal.ZERO;
        int totalExcluidoLegajos = 0;
        Map<BancoArchivoAcreditacion, Integer> esperadoLegajos = new LinkedHashMap<>();
        Map<BancoArchivoAcreditacion, BigDecimal> esperadoImporte = new LinkedHashMap<>();
        for (BancoArchivoAcreditacion banco : BancoArchivoAcreditacion.values()) {
            esperadoLegajos.put(banco, 0);
            esperadoImporte.put(banco, BigDecimal.ZERO);
        }
        List<ControlAcreditacion.Faltante> faltantes = new ArrayList<>();

        for (Long legajoId : legajoIds) {
            BigDecimal importeNeto = importesPorLegajo.getOrDefault(legajoId, BigDecimal.ZERO);
            totalGeneralImporte = totalGeneralImporte.add(importeNeto);
            PersonaAcreditacion persona = personas.get(legajoId);
            LiquidacionAcreditacion liquidacion = liquidaciones.get(legajoId);

            if (excluidos.contains(legajoId)) {
                totalExcluidoLegajos++;
                totalExcluidoImporte = totalExcluidoImporte.add(importeNeto);
                faltantes.add(faltante(legajoId, persona, liquidacion, importeNeto,
                        ValidadorAcreditacion.MOTIVO_EXCLUIDO, "Legajo excluido en el período", null));
                continue;
            }

            List<LegajoBancoView> filas = filasPorLegajo.get(legajoId);
            if (filas == null || filas.isEmpty()) {
                filas = historialLectura(historialPorLegajo.get(legajoId));
            }
            if (filas == null || filas.isEmpty()) {
                faltantes.add(faltante(legajoId, persona, liquidacion, importeNeto,
                        ValidadorAcreditacion.MOTIVO_SIN_CBU,
                        "Sin CBU en " + anho + "/" + String.format("%02d", mes)
                                + " ni historial en legajo_banco",
                        null));
                continue;
            }
            if (persona == null) {
                faltantes.add(faltante(legajoId, null, liquidacion, importeNeto,
                        ValidadorAcreditacion.MOTIVO_SIN_PERSONA,
                        "No existe persona para el legajo", bancoSugerido(filas)));
                continue;
            }
            if (liquidacion == null) {
                faltantes.add(faltante(legajoId, persona, null, importeNeto,
                        ValidadorAcreditacion.MOTIVO_SIN_LIQUIDACION,
                        "No existe liquidación para el período", bancoSugerido(filas)));
                continue;
            }

            List<FilaAcreditacion> entradas = new ArrayList<>();
            for (LegajoBancoView fila : filas) {
                entradas.add(FilaAcreditacion.builder()
                        .legajoBancoId(fila.getLegajoBancoId())
                        .legajoId(legajoId)
                        .cbu(fila.getCbu())
                        .fijo(fila.getFijo())
                        .porcentaje(fila.getPorcentaje())
                        .resto(fila.getResto())
                        .build());
            }
            List<FilaAcreditacion> calculadas = CalculadoraRepartoAcreditacion.calcular(entradas, importeNeto);
            Set<String> motivos = new LinkedHashSet<>();
            BigDecimal importeValido = BigDecimal.ZERO;
            int filasValidas = 0;
            for (FilaAcreditacion fila : calculadas) {
                BancoArchivoAcreditacion banco = bancoDe(fila.getCbu());
                List<String> motivosFila = ValidadorAcreditacion.motivos(legajoId, fila.getCbu(),
                        fila.getAcreditado(), persona.cuil(), true, true, Set.of(), banco, null);
                if (motivosFila.isEmpty()) {
                    esperadoLegajos.merge(banco, 1, Integer::sum);
                    esperadoImporte.merge(banco, fila.getAcreditado(), BigDecimal::add);
                    importeValido = importeValido.add(fila.getAcreditado());
                    filasValidas++;
                } else {
                    motivos.addAll(motivosFila);
                }
            }
            BigDecimal faltanteImporte = importeNeto.subtract(importeValido);
            if (!motivos.isEmpty() && (filasValidas == 0 || faltanteImporte.compareTo(BigDecimal.ZERO) > 0)) {
                faltantes.add(faltante(legajoId, persona, liquidacion, importeNeto,
                        String.join("; ", motivos), detalleValidacion(motivos), bancoSugerido(filas)));
            }
        }

        List<ControlAcreditacion.Banco> bancos = new ArrayList<>();
        for (BancoArchivoAcreditacion banco : BancoArchivoAcreditacion.values()) {
            ControlAcreditacion.Resumen esperado = ControlAcreditacion.Resumen.builder()
                    .legajos(esperadoLegajos.getOrDefault(banco, 0))
                    .importe(esperadoImporte.getOrDefault(banco, BigDecimal.ZERO))
                    .build();
            ArchivoAcreditacionJob job = buscarJob(banco, anho, mes, salida, dependenciaId, codigoId, fechaPago);
            ControlAcreditacion.Job generado = job == null ? null : ControlAcreditacion.Job.builder()
                    .jobId(job.getJobId())
                    .estado(job.getEstado() == null ? null : job.getEstado().name())
                    .completo(job.isCompleto())
                    .cantidad(job.getCantidad())
                    .total(job.getTotal())
                    .fechaPago(job.getFechaPago())
                    .finalizado(job.getFinalizado())
                    .nombreArchivo(job.getNombreArchivo())
                    .build();
            int generadoLegajos = generado == null || generado.getCantidad() == null ? 0 : generado.getCantidad();
            BigDecimal generadoImporte = generado == null || generado.getTotal() == null
                    ? BigDecimal.ZERO : generado.getTotal();
            ControlAcreditacion.Resumen diferencia = ControlAcreditacion.Resumen.builder()
                    .legajos(esperado.getLegajos() - generadoLegajos)
                    .importe(esperado.getImporte().subtract(generadoImporte))
                    .build();
            bancos.add(ControlAcreditacion.Banco.builder()
                    .banco(banco.getCodigo())
                    .esperado(esperado)
                    .generado(generado)
                    .diferencia(diferencia)
                    .build());
        }

        BigDecimal generadoTotal = BigDecimal.ZERO;
        int diferenciaLegajosPorJob = 0;
        for (ControlAcreditacion.Banco banco : bancos) {
            if (banco.getGenerado() != null && banco.getGenerado().getTotal() != null) {
                generadoTotal = generadoTotal.add(banco.getGenerado().getTotal());
            }
            diferenciaLegajosPorJob += Math.max(0, banco.getDiferencia().getLegajos());
        }
        long faltantesNoExcluidos = faltantes.stream()
                .filter(f -> !ValidadorAcreditacion.MOTIVO_EXCLUIDO.equals(f.getMotivo()))
                .count();
        int diferenciaLegajos = Math.toIntExact(faltantesNoExcluidos) + diferenciaLegajosPorJob;
        BigDecimal diferenciaImporte = totalGeneralImporte.subtract(totalExcluidoImporte).subtract(generadoTotal);
        boolean completa = diferenciaImporte.compareTo(BigDecimal.ZERO) == 0
                && diferenciaLegajos == 0
                && bancos.stream().allMatch(b -> b.getDiferencia().getLegajos() == 0
                        && b.getDiferencia().getImporte().compareTo(BigDecimal.ZERO) == 0);

        return ControlAcreditacion.builder()
                .anho(anho)
                .mes(mes)
                .filtros(ControlAcreditacion.Filtros.builder()
                        .salida(salida)
                        .dependenciaId(dependenciaId)
                        .codigoId(codigoId)
                        .cci(Boolean.TRUE.equals(filtro.getCci()))
                        .fechaPago(fechaPago)
                        .build())
                .totalGeneral(ControlAcreditacion.Resumen.builder()
                        .legajos(legajoIds.size())
                        .importe(totalGeneralImporte)
                        .build())
                .totalExcluidos(ControlAcreditacion.Resumen.builder()
                        .legajos(totalExcluidoLegajos)
                        .importe(totalExcluidoImporte)
                        .build())
                .cobertura(ControlAcreditacion.Cobertura.builder()
                        .completa(completa)
                        .diferenciaLegajos(diferenciaLegajos)
                        .diferenciaImporte(diferenciaImporte)
                        .build())
                .bancos(bancos)
                .faltantes(faltantes)
                .build();
    }

    private Map<Long, BigDecimal> cargarUniverso(Integer anho, Integer mes, int codigoId) {
        Map<Long, BigDecimal> importes = new LinkedHashMap<>();
        if (codigoId > 0) {
            for (NovedadAcreditacionView novedad : safeList(novedadGateway.porCodigo(codigoId, anho, mes))) {
                if (novedad == null || novedad.legajoId() == null) {
                    continue;
                }
                BigDecimal importe = novedad.importe() == null ? BigDecimal.ZERO : novedad.importe().abs();
                importes.put(novedad.legajoId(), importe);
            }
            return importes;
        }
        for (ItemAcreditacionView item : safeList(itemGateway.netoPositivo(anho, mes))) {
            if (item != null && item.legajoId() != null && item.codigoId() != null
                    && CODIGO_NETO.equals(item.codigoId()) && item.importe() != null
                    && item.importe().compareTo(BigDecimal.ZERO) > 0) {
                importes.put(item.legajoId(), item.importe());
            }
        }
        return importes;
    }

    private void aplicarFiltros(Map<Long, BigDecimal> importes, Map<Long, LiquidacionAcreditacion> liquidaciones,
            String salida, int dependenciaId) {
        if ("T".equals(salida) && dependenciaId == 0) {
            return;
        }
        List<Long> aEliminar = new ArrayList<>();
        for (Long legajoId : importes.keySet()) {
            LiquidacionAcreditacion liquidacion = liquidaciones.get(legajoId);
            if (liquidacion == null) {
                aEliminar.add(legajoId);
                continue;
            }
            if (!"T".equals(salida) && !salida.equalsIgnoreCase(nvlString(liquidacion.getSalida()))) {
                aEliminar.add(legajoId);
                continue;
            }
            if (dependenciaId != 0 && !Objects.equals(liquidacion.getDependenciaId(), dependenciaId)) {
                aEliminar.add(legajoId);
            }
        }
        for (Long legajoId : aEliminar) {
            importes.remove(legajoId);
        }
    }

    private List<LegajoBancoView> historialLectura(List<LegajoBancoView> historial) {
        if (historial == null || historial.isEmpty()) {
            return List.of();
        }
        LegajoBancoView ultimo = historial.getFirst();
        return historial.stream()
                .filter(fila -> fila.getAnho() == ultimo.getAnho() && fila.getMes() == ultimo.getMes())
                .toList();
    }

    private ArchivoAcreditacionJob buscarJob(BancoArchivoAcreditacion banco, Integer anho, Integer mes,
            String salida, int dependenciaId, int codigoId, LocalDate fechaPago) {
        List<ArchivoAcreditacionJob> jobs = safeList(jobRepository.findAllByPeriodo(anho, mes, banco));
        return jobs.stream()
                .filter(Objects::nonNull)
                .filter(job -> job.getEstado() == EstadoArchivoAcreditacionJob.COMPLETADO)
                .filter(job -> salida.equalsIgnoreCase(normalizarSalida(job.getSalida())))
                .filter(job -> nvl(job.getDependenciaId()) == dependenciaId)
                .filter(job -> nvl(job.getCodigoId()) == codigoId)
                .filter(job -> fechaPago == null || fechaPago.equals(job.getFechaPago()))
                .max(Comparator.comparing(this::fechaFinalizado,
                        Comparator.nullsFirst(Comparator.naturalOrder())))
                .orElse(null);
    }

    private LocalDateTime fechaFinalizado(ArchivoAcreditacionJob job) {
        if (job.getFinalizado() != null) {
            return job.getFinalizado();
        }
        return job.getCreated();
    }

    private ControlAcreditacion.Faltante faltante(Long legajoId, PersonaAcreditacion persona,
            LiquidacionAcreditacion liquidacion, BigDecimal importeNeto, String motivo, String detalle,
            String bancoSugerido) {
        String apellidoNombre = persona == null ? ""
                : persona.apellido() + ", " + persona.nombre();
        String documento = persona == null || persona.documento() == null ? null
                : persona.documento().toPlainString();
        Integer dependenciaId = liquidacion != null && liquidacion.getDependenciaId() != null
                ? liquidacion.getDependenciaId()
                : persona == null ? null : persona.dependenciaId();
        String salida = liquidacion != null && liquidacion.getSalida() != null
                ? liquidacion.getSalida()
                : persona == null ? null : persona.salida();
        return ControlAcreditacion.Faltante.builder()
                .legajoId(legajoId)
                .apellidoNombre(apellidoNombre)
                .documento(documento)
                .dependenciaId(dependenciaId)
                .salida(salida)
                .importeNeto(importeNeto)
                .motivo(motivo)
                .detalle(detalle)
                .bancoSugerido(bancoSugerido)
                .build();
    }

    private String bancoSugerido(List<LegajoBancoView> filas) {
        if (filas == null || filas.isEmpty()) {
            return null;
        }
        for (LegajoBancoView fila : filas) {
            if (fila.getCbu() != null && fila.getCbu().startsWith(ValidadorAcreditacion.PREFIJO_CBU_SANTANDER)) {
                return BancoArchivoAcreditacion.SANTANDER.getCodigo();
            }
        }
        return BancoArchivoAcreditacion.OTROS_BANCOS.getCodigo();
    }

    private BancoArchivoAcreditacion bancoDe(String cbu) {
        String valor = cbu == null ? "" : cbu;
        return valor.startsWith(ValidadorAcreditacion.PREFIJO_CBU_SANTANDER)
                ? BancoArchivoAcreditacion.SANTANDER
                : BancoArchivoAcreditacion.OTROS_BANCOS;
    }

    private String detalleValidacion(Set<String> motivos) {
        return MessageFormat.format("Validación de acreditación: {0}", String.join("; ", motivos));
    }

    private static <T> List<T> safeList(List<T> lista) {
        return lista == null ? List.of() : lista;
    }

    private static String nvlString(String valor) {
        return valor == null ? "" : valor;
    }

    private static int nvl(Integer valor) {
        return valor == null ? 0 : valor;
    }

    private static String normalizarSalida(String salida) {
        if (salida == null) {
            return "T";
        }
        return switch (salida.toUpperCase()) {
            case "A", "D" -> salida.toUpperCase();
            default -> "T";
        };
    }

    private static void validar(ControlAcreditacionFiltro filtro) {
        if (filtro == null || filtro.getAnho() == null || filtro.getMes() == null) {
            throw new ArchivoAcreditacionException("Debe indicar año y mes");
        }
        if (filtro.getMes() < 1 || filtro.getMes() > 12) {
            throw new ArchivoAcreditacionException("Mes inválido");
        }
    }
}
