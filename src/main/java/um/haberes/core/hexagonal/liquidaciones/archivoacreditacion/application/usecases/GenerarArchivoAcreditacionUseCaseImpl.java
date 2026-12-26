package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.usecases;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.exception.ArchivoAcreditacionException;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.AcreditacionArchivoView;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ArchivoAcreditacionFiltro;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.BancoArchivoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ValidadorAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.EtapaArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.LegajoAcreditar;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ProgresoArchivoAcreditacionJob;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.RechazoAcreditacion;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.layout.SantanderLayout;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.in.GenerarArchivoAcreditacionUseCase;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.in.PrepararAcreditacionesUseCase;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.AcreditacionArchivoGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.AcreditacionBancariaGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.ports.out.LiquidacionArchivoGateway;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.ExcluidoView;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.LegajoBancoView;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.domain.model.LiquidacionAcreditacion;

/**
 * Réplica de {@code generateFileSantanderAll}/{@code generateFileOtrosBancosAll} y de las
 * variantes {@code Collection} (individuales) del legacy.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class GenerarArchivoAcreditacionUseCaseImpl implements GenerarArchivoAcreditacionUseCase {

    private static final String MOTIVO_CBU = ValidadorAcreditacion.MOTIVO_CBU;

    private final AcreditacionBancariaGateway acreditacionCrossSlice;
    private final LiquidacionArchivoGateway liquidacionGateway;
    private final AcreditacionArchivoGateway acreditacionGateway;
    private final PrepararAcreditacionesUseCase prepararAcreditacionesUseCase;

    private enum Banco {
        SANTANDER, OTROS_BANCOS
    }

    @Override
    @Transactional
    public ArchivoAcreditacion generarSantander(ArchivoAcreditacionFiltro filtro) {
        return generarSantander(filtro, ProgresoArchivoAcreditacionJob.ninguno());
    }

    @Override
    @Transactional
    public ArchivoAcreditacion generarSantander(ArchivoAcreditacionFiltro filtro,
            ProgresoArchivoAcreditacionJob progreso) {
        return generar(filtro, Banco.SANTANDER, progreso);
    }

    @Override
    @Transactional
    public ArchivoAcreditacion generarOtrosBancos(ArchivoAcreditacionFiltro filtro) {
        return generarOtrosBancos(filtro, ProgresoArchivoAcreditacionJob.ninguno());
    }

    @Override
    @Transactional
    public ArchivoAcreditacion generarOtrosBancos(ArchivoAcreditacionFiltro filtro,
            ProgresoArchivoAcreditacionJob progreso) {
        return generar(filtro, Banco.OTROS_BANCOS, progreso);
    }

    private ArchivoAcreditacion generar(ArchivoAcreditacionFiltro filtro, Banco banco,
            ProgresoArchivoAcreditacionJob progreso) {
        validar(filtro);
        Integer anho = filtro.getAnho();
        Integer mes = filtro.getMes();
        LocalDate fechaPago = filtro.getFechaPago();
        boolean individual = Boolean.TRUE.equals(filtro.getIndividual());
        boolean cci = Boolean.TRUE.equals(filtro.getCci()) && banco == Banco.OTROS_BANCOS;
        int numEnvio = filtro.getNumEnvio() == null || filtro.getNumEnvio() <= 0 ? 1 : filtro.getNumEnvio();
        int acuerdo = switch (banco) {
            case SANTANDER -> SantanderLayout.ACUERDO_SANTANDER;
            case OTROS_BANCOS -> cci ? SantanderLayout.ACUERDO_OTROS_BANCOS_CCI
                    : SantanderLayout.ACUERDO_OTROS_BANCOS;
        };
        int formaPago = switch (banco) {
            case SANTANDER -> SantanderLayout.FORMA_PAGO_SANTANDER;
            case OTROS_BANCOS -> cci ? SantanderLayout.FORMA_PAGO_OTROS_BANCOS_CCI
                    : SantanderLayout.FORMA_PAGO_OTROS_BANCOS;
        };

        List<Candidato> candidatos;
        if (individual) {
            candidatos = candidatosIndividuales(filtro);
        } else {
            progreso.etapa(EtapaArchivoAcreditacionJob.PREPARANDO);
            prepararPeriodo(filtro, progreso);
            progreso.etapa(EtapaArchivoAcreditacionJob.GENERANDO);
            candidatos = candidatosMasivo(filtro, banco);
        }
        if (candidatos.isEmpty()) {
            throw new ArchivoAcreditacionException("No hay legajos para acreditar en el período");
        }

        Set<Long> excluidos = individual ? Set.of()
                : acreditacionCrossSlice.excluidosPorPeriodo(anho, mes).stream().map(ExcluidoView::legajoId)
                        .collect(Collectors.toSet());

        List<String> lineas = new ArrayList<>();
        lineas.add(SantanderLayout.header(acuerdo, numEnvio));
        List<RechazoAcreditacion> rechazos = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal totalRechazado = BigDecimal.ZERO;
        int cantidad = 0;

        for (Candidato candidato : candidatos) {
            if (individual) {
                acreditacionCrossSlice.eliminarExcluido(candidato.legajoId(), anho, mes);
            }
            BigDecimal importe = candidato.acreditado() == null ? BigDecimal.ZERO : candidato.acreditado();
            String apellidoNombre = candidato.apellidoNombre() == null ? "" : candidato.apellidoNombre();

            List<String> motivos = motivos(candidato, banco, excluidos);
            if (!motivos.isEmpty()) {
                totalRechazado = totalRechazado.add(importe);
                rechazos.add(RechazoAcreditacion.builder()
                        .legajoId(candidato.legajoId())
                        .apellidoNombre(apellidoNombre)
                        .motivo(String.join("; ", motivos))
                        .importe(importe)
                        .subtotal(totalRechazado)
                        .build());
                continue;
            }

            lineas.add(SantanderLayout.detalle(candidato.legajoId(), anho, mes, apellidoNombre,
                    candidato.cuil(), candidato.cbu(), fechaPago, importe, formaPago));
            total = total.add(importe);
            cantidad++;
            liquidacionGateway.acreditar(candidato.liquidacion(),
                    fechaPago.atStartOfDay().atOffset(ZoneOffset.UTC));
        }

        if (cantidad == 0) {
            throw new ArchivoAcreditacionException(
                    "Ningún legajo del período pudo acreditarse. Revise la grilla de rechazos.");
        }

        lineas.add(SantanderLayout.trailer(total, cantidad));
        boolean periodoAcreditado = false;
        if (!individual) {
            marcarPeriodo(anho, mes);
            periodoAcreditado = true;
        }

        return ArchivoAcreditacion.builder()
                .nombreArchivo(nombreArchivo(banco, individual, anho, mes, cci))
                .contenido(SantanderLayout.serializar(lineas))
                .cantidad(cantidad)
                .total(total)
                .periodoAcreditado(periodoAcreditado)
                .rechazos(rechazos)
                .advertencias(individual ? List.of()
                        : List.of("La orden de pago se genera en el proceso separado."))
                .build();
    }

    private List<String> motivos(Candidato candidato, Banco banco, Set<Long> excluidos) {
        boolean personaPresente = candidato.personaPresente();
        String cuil = personaPresente ? candidato.cuil() : null;
        return ValidadorAcreditacion.motivos(candidato.legajoId(), candidato.cbu(), candidato.acreditado(),
                cuil, personaPresente, candidato.liquidacion() != null, excluidos,
                banco == Banco.SANTANDER ? BancoArchivoAcreditacion.SANTANDER
                        : BancoArchivoAcreditacion.OTROS_BANCOS,
                candidato.motivoForzado());
    }

    private void prepararPeriodo(ArchivoAcreditacionFiltro filtro, ProgresoArchivoAcreditacionJob progreso) {
        Integer codigoId = filtro.getCodigoId() == null ? 0 : filtro.getCodigoId();
        if (codigoId > 0) {
            prepararAcreditacionesUseCase.prepararPorCodigo(filtro.getAnho(), filtro.getMes(), codigoId, progreso);
        } else {
            prepararAcreditacionesUseCase.prepararPeriodo(filtro.getAnho(), filtro.getMes(), progreso);
        }
    }

    private List<Candidato> candidatosMasivo(ArchivoAcreditacionFiltro filtro, Banco banco) {
        String salida = normalizarSalida(filtro.getSalida());
        int dependenciaId = filtro.getDependenciaId() == null ? 0 : filtro.getDependenciaId();
        int codigoId = filtro.getCodigoId() == null ? 0 : filtro.getCodigoId();
        List<LegajoBancoView> legajoBancos;
        if (banco == Banco.SANTANDER) {
            legajoBancos = codigoId > 0
                    ? acreditacionCrossSlice.legajosSantanderConCodigo(salida, filtro.getAnho(), filtro.getMes(),
                            dependenciaId, codigoId)
                    : acreditacionCrossSlice.legajosSantander(salida, filtro.getAnho(), filtro.getMes(), dependenciaId);
        } else {
            legajoBancos = codigoId > 0
                    ? acreditacionCrossSlice.legajosOtrosBancosConCodigo(salida, filtro.getAnho(), filtro.getMes(),
                            dependenciaId, codigoId)
                    : acreditacionCrossSlice.legajosOtrosBancos(salida, filtro.getAnho(), filtro.getMes(), dependenciaId);
        }
        return legajoBancos.stream()
                .map(legajoBanco -> {
                    var persona = legajoBanco.getPersona();
                    return new Candidato(legajoBanco.getLegajoId(), legajoBanco.getCbu(),
                            legajoBanco.getAcreditado(),
                            persona == null ? null : persona.getApellidoNombre(),
                            persona == null ? null : persona.getCuil(), persona != null,
                            legajoBanco.getLiquidacion(), null);
                })
                .toList();
    }

    private List<Candidato> candidatosIndividuales(ArchivoAcreditacionFiltro filtro) {
        List<Candidato> candidatos = new ArrayList<>();
        Set<String> vistos = new HashSet<>();
        for (LegajoAcreditar legajo : filtro.getLegajos()) {
            if (legajo.getLegajoId() == null) {
                continue;
            }
            String cbu = legajo.getCbu() == null ? "" : legajo.getCbu();
            if (!vistos.add(legajo.getLegajoId() + ":" + cbu)) {
                continue;
            }
            LegajoBancoView legajoBanco = acreditacionCrossSlice.buscarLegajoPorUnique(legajo.getLegajoId(),
                    filtro.getAnho(), filtro.getMes(), cbu);
            if (legajoBanco == null) {
                candidatos.add(new Candidato(legajo.getLegajoId(), cbu, legajo.getAcreditado(), null, null,
                        false, null, MOTIVO_CBU));
            } else {
                BigDecimal acreditado = legajo.getAcreditado() == null ? legajoBanco.getAcreditado()
                        : legajo.getAcreditado();
                var persona = legajoBanco.getPersona();
                candidatos.add(new Candidato(legajo.getLegajoId(), cbu, acreditado,
                        persona == null ? null : persona.getApellidoNombre(),
                        persona == null ? null : persona.getCuil(), persona != null,
                        legajoBanco.getLiquidacion(), null));
            }
        }
        return candidatos;
    }

    private void marcarPeriodo(Integer anho, Integer mes) {
        var existente = acreditacionGateway.porPeriodo(anho, mes);
        if (existente.isPresent()) {
            AcreditacionArchivoView actual = existente.get();
            actual.setAcreditado((byte) 1);
            acreditacionGateway.actualizar(actual);
            return;
        }
        acreditacionGateway.crear(AcreditacionArchivoView.builder()
                .anho(anho)
                .mes(mes)
                .acreditado((byte) 1)
                .ordenContable(0)
                .sueldosOriginal(BigDecimal.ZERO)
                .sueldosAjustados(BigDecimal.ZERO)
                .contribucionesPatronales(BigDecimal.ZERO)
                .build());
    }

    private static String nombreArchivo(Banco banco, boolean individual, Integer anho, Integer mes, boolean cci) {
        String base = banco == Banco.SANTANDER ? "santander" : "otrosbancos";
        String sufijo = individual ? "-individual" : "";
        return String.format("%s%s-%d-%02d%s.txt", base, sufijo, anho, mes, cci && !individual ? "-cci" : "");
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

    private static void validar(ArchivoAcreditacionFiltro filtro) {
        if (filtro == null || filtro.getAnho() == null || filtro.getMes() == null) {
            throw new ArchivoAcreditacionException("Debe indicar año y mes");
        }
        if (filtro.getMes() < 1 || filtro.getMes() > 12) {
            throw new ArchivoAcreditacionException("Mes inválido");
        }
        if (filtro.getFechaPago() == null) {
            throw new ArchivoAcreditacionException("Debe indicar la fecha de pago");
        }
        if (Boolean.TRUE.equals(filtro.getIndividual())
                && (filtro.getLegajos() == null || filtro.getLegajos().isEmpty())) {
            throw new ArchivoAcreditacionException("Debe indicar al menos un legajo a acreditar");
        }
    }

    private record Candidato(Long legajoId, String cbu, BigDecimal acreditado, String apellidoNombre,
            String cuil, boolean personaPresente, LiquidacionAcreditacion liquidacion, String motivoForzado) {
    }
}
