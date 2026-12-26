package um.haberes.core.hexagonal.liquidaciones.recibo.application.service;

import tools.jackson.databind.DeserializationFeature;

import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.recibo.application.exception.ReciboException;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ContribucionLegajoRecibo;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.EmpresaReciboView;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ItemDetalleReciboView;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ItemReciboView;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.LiquidacionReciboView;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.Recibo;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ReciboContenido;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ReciboContenido.Empleador;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ReciboContenido.Linea;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ReciboContenido.Periodo;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ReciboContenido.Trabajador;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ReciboEvento;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.CargoLiquidacionReciboGateway;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ContribucionReciboGateway;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.EmpresaReciboGateway;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ItemDetalleReciboGateway;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ItemReciboGateway;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.LiquidacionReciboGateway;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ReciboEventoRepository;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ReciboRepository;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ReciboMaestrosGateway;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.CodigoGrupoView;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ControlPeriodoView;

@Service
@RequiredArgsConstructor
public class ReciboService {

    private static final int CODIGO_TOTAL_REMUNERATIVO = 96;
    private static final int CODIGO_TOTAL_NO_REMUNERATIVO = 97;
    private static final int CODIGO_TOTAL_DEDUCCIONES = 98;
    private static final int CODIGO_NETO = 99;
    private static final String SECCION_REMUNERATIVO = "REMUNERATIVO";
    private static final String SECCION_NO_REMUNERATIVO = "NO_REMUNERATIVO";
    private static final String SECCION_DEDUCCION = "DEDUCCION";
    private static final String SECCION_CONTRIBUCION = "CONTRIBUCION";
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ReciboRepository reciboRepository;
    private final ReciboEventoRepository eventoRepository;
    private final EmpresaReciboGateway empresaGateway;
    private final LiquidacionReciboGateway liquidacionGateway;
    private final ReciboMaestrosGateway maestrosCrossSlice;
    private final ItemReciboGateway itemGateway;
    private final ItemDetalleReciboGateway itemDetalleGateway;
    private final ContribucionReciboGateway contribucionGateway;
    private final CargoLiquidacionReciboGateway cargoLiquidacionGateway;
    private final ObjectMapper objectMapper = JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).build();

    public List<Recibo> findByLegajo(Long legajoId, Integer anho, Integer mes) {
        return reciboRepository.findByLegajoAndPeriodo(legajoId, anho, mes);
    }

    public List<Recibo> findByPeriodo(Integer anho, Integer mes) {
        return reciboRepository.findByPeriodo(anho, mes);
    }

    public Recibo find(Long reciboId) {
        return reciboRepository.findById(reciboId)
                .orElseThrow(() -> new ReciboException("No se encontró el recibo " + reciboId));
    }

    public ReciboContenido contenido(Long reciboId) {
        Recibo recibo = find(reciboId);
        try {
            return objectMapper.readValue(recibo.getContenidoJson(), ReciboContenido.class);
        } catch (JacksonException e) {
            throw new ReciboException("El contenido del recibo " + reciboId + " no es válido");
        }
    }

    public Recibo findByCodigo(String codigo) {
        return reciboRepository.findByCodigoVerificacion(codigo)
                .orElseThrow(() -> new ReciboException("No se encontró el recibo con código " + codigo));
    }

    @Transactional
    public synchronized Recibo emitir(Long legajoId, Integer anho, Integer mes, String tipo) {
        String tipoNormalizado = normalizarTipo(tipo);
        ReciboContenido contenido = construir(legajoId, anho, mes, tipoNormalizado);
        int secuencia = (int) reciboRepository.countByPeriodoAndTipo(anho, mes, tipoNormalizado) + 1;
        String numero = numero(anho, mes, tipoNormalizado, secuencia);
        ReciboContenido contenidoConNumero = conNumero(contenido, numero);
        String json = serializar(contenidoConNumero);
        Recibo recibo = Recibo.builder()
                .numero(numero)
                .secuencia(secuencia)
                .legajoId(legajoId)
                .anho(anho)
                .mes(mes)
                .tipo(tipoNormalizado)
                .estado("EMITIDO")
                .fechaEmision(OffsetDateTime.now(ZoneOffset.UTC))
                .hashContenido(hash(json))
                .codigoVerificacion(codigo())
                .contenidoJson(json)
                .totalRemunerativo(contenidoConNumero.totalRemunerativo())
                .totalNoRemunerativo(contenidoConNumero.totalNoRemunerativo())
                .totalDeduccion(contenidoConNumero.totalDeduccion())
                .totalNeto(contenidoConNumero.neto())
                .totalContribuciones(contenidoConNumero.totalContribuciones())
                .build();
        Recibo guardado = reciboRepository.save(recibo);
        eventoRepository.save(ReciboEvento.builder()
                .reciboId(guardado.getReciboId())
                .evento("EMITIDO")
                .fecha(LocalDateTime.now())
                .detalle("Emisión del recibo " + numero)
                .build());
        return guardado;
    }

    @Transactional
    public Recibo registrarEntrega(Long reciboId, String medio, Long usuarioId, String ip) {
        Recibo recibo = find(reciboId);
        registrarEvento(reciboId, "ENTREGADO", medio == null ? "PORTAL" : medio, usuarioId, ip);
        return recibo;
    }

    @Transactional
    public void registrarEvento(Long reciboId, String evento, String detalle, Long usuarioId, String ip) {
        find(reciboId);
        eventoRepository.save(ReciboEvento.builder()
                .reciboId(reciboId)
                .evento(evento)
                .usuarioId(usuarioId)
                .fecha(LocalDateTime.now())
                .ip(ip)
                .detalle(detalle)
                .build());
    }

    @Transactional
    public Recibo anular(Long reciboId, String motivo, Long usuarioId, String ip) {
        Recibo recibo = find(reciboId);
        recibo.setEstado("ANULADO");
        Recibo guardado = reciboRepository.save(recibo);
        eventoRepository.save(ReciboEvento.builder()
                .reciboId(reciboId)
                .evento("ANULADO")
                .usuarioId(usuarioId)
                .fecha(LocalDateTime.now())
                .ip(ip)
                .detalle(motivo == null ? "" : motivo)
                .build());
        return guardado;
    }

    private ReciboContenido construir(Long legajoId, Integer anho, Integer mes, String tipo) {
        LiquidacionReciboView liquidacion = liquidacionGateway
                .porPeriodoLegajo(anho, mes, legajoId, 0)
                .orElseThrow(() -> new ReciboException(
                        "No hay liquidación para el legajo " + legajoId + " en " + textoPeriodo(anho, mes)));
        EmpresaReciboView empresa = empresaGateway.findActual()
                .orElseThrow(() -> new ReciboException("Configure la empresa emisora antes de emitir recibos"));
        ControlPeriodoView control = maestrosCrossSlice.controlPeriodo(anho, mes);
        List<ItemReciboView> items = itemGateway.porLegajo(legajoId, anho, mes);
        if (items.isEmpty()) {
            throw new ReciboException("El legajo " + legajoId + " no tiene items en el período");
        }
        List<ItemDetalleReciboView> detalles = itemDetalleGateway.findAll(legajoId, anho, mes);
        if (detalles.isEmpty()) {
            detalles = itemDetalleGateway.generar(legajoId, anho, mes);
        }
        Map<Integer, ItemDetalleReciboView> traza = detalles.stream()
                .collect(Collectors.toMap(ItemDetalleReciboView::codigoId, detalle -> detalle, (a, b) -> a));
        Map<Integer, CodigoGrupoView> grupos = maestrosCrossSlice.gruposCodigo().stream()
                .collect(Collectors.toMap(CodigoGrupoView::codigoId, grupo -> grupo, (a, b) -> a));

        List<Linea> remunerativos = new ArrayList<>();
        List<Linea> noRemunerativos = new ArrayList<>();
        List<Linea> deducciones = new ArrayList<>();
        for (ItemReciboView item : items) {
            if (esTotal(item.codigoId())) {
                continue;
            }
            CodigoGrupoView grupo = grupos.get(item.codigoId());
            if (grupo == null) {
                continue;
            }
            String seccion = seccion(grupo);
            if (seccion == null) {
                continue;
            }
            Linea linea = linea(seccion, item, traza.get(item.codigoId()));
            if (SECCION_REMUNERATIVO.equals(seccion)) {
                remunerativos.add(linea);
            } else if (SECCION_NO_REMUNERATIVO.equals(seccion)) {
                noRemunerativos.add(linea);
            } else {
                deducciones.add(linea);
            }
        }

        ContribucionLegajoRecibo contribucion = contribucionGateway
                .calcularLegajo(anho, mes, legajoId).orElse(null);
        List<Linea> contribuciones = contribucion == null ? List.of()
                : contribucion.lineas().stream()
                        .map(linea -> new Linea(SECCION_CONTRIBUCION, linea.codigo(), linea.nombre(),
                                BigDecimal.ONE, "U", linea.base(), linea.tasa(), linea.importe(),
                                linea.rubro()))
                        .toList();

        BigDecimal totalRemunerativo = importe(items, CODIGO_TOTAL_REMUNERATIVO,
                sumar(remunerativos));
        BigDecimal totalNoRemunerativo = importe(items, CODIGO_TOTAL_NO_REMUNERATIVO,
                sumar(noRemunerativos));
        BigDecimal totalDeduccion = importe(items, CODIGO_TOTAL_DEDUCCIONES, sumar(deducciones));
        BigDecimal neto = importe(items, CODIGO_NETO,
                totalRemunerativo.add(totalNoRemunerativo).subtract(totalDeduccion));
        BigDecimal totalContribuciones = contribucion == null ? BigDecimal.ZERO : contribucion.total();
        BigDecimal costoTotalEmpleador = totalRemunerativo.add(totalNoRemunerativo)
                .add(totalContribuciones).setScale(2, java.math.RoundingMode.HALF_UP);

        return new ReciboContenido(anho, mes, tipo, null,
                new Empleador(empresa.razonSocial(), empresa.cuit(), empresa.domicilio(),
                        empresa.localidad()),
                trabajador(liquidacion, legajoId, anho, mes),
                periodo(control),
                remunerativos, noRemunerativos, deducciones, contribuciones,
                totalRemunerativo, totalNoRemunerativo, totalDeduccion, totalContribuciones,
                neto, costoTotalEmpleador);
    }

    private Trabajador trabajador(LiquidacionReciboView liquidacion, Long legajoId, Integer anho, Integer mes) {
        String nombre = liquidacion.personaPresente() ? liquidacion.apellidoNombre() : "";
        String cuil = liquidacion.personaPresente() ? liquidacion.cuil() : "";
        String documento = liquidacion.personaPresente() && liquidacion.documento() != null
                ? liquidacion.documento().toPlainString() : "";
        String fechaIngreso = liquidacion.personaPresente()
                ? fecha(liquidacion.altaAdministrativa() != null
                        ? liquidacion.altaAdministrativa() : liquidacion.altaDocente())
                : "";
        String categoria = cargoLiquidacionGateway.primeraCategoriaNombre(legajoId, anho, mes)
                .orElse("");
        return new Trabajador(legajoId, cuil, documento, nombre, categoria, fechaIngreso, "");
    }

    private Periodo periodo(ControlPeriodoView control) {
        return new Periodo(fecha(control.fechaDesde()), fecha(control.fechaHasta()),
                fecha(control.fechaPago()), fecha(control.fechaDeposito()));
    }

    private Linea linea(String seccion, ItemReciboView item, ItemDetalleReciboView detalle) {
        BigDecimal cantidad = detalle == null ? BigDecimal.ONE : detalle.cantidad();
        String unidad = detalle == null ? "U" : detalle.unidad();
        BigDecimal base = detalle == null ? item.importe() : detalle.baseCalculo();
        BigDecimal porcentaje = detalle == null ? null : detalle.porcentaje();
        return new Linea(seccion, String.valueOf(item.codigoId()),
                item.codigoNombre(), cantidad, unidad, base, porcentaje, item.importe(), null);
    }

    private String seccion(CodigoGrupoView grupo) {
        if (grupo.remunerativo() != null && grupo.remunerativo() == 1) {
            return SECCION_REMUNERATIVO;
        }
        if (grupo.noRemunerativo() != null && grupo.noRemunerativo() == 1) {
            return SECCION_NO_REMUNERATIVO;
        }
        if (grupo.deduccion() != null && grupo.deduccion() == 1) {
            return SECCION_DEDUCCION;
        }
        return null;
    }

    private boolean esTotal(Integer codigoId) {
        return codigoId != null && (codigoId == CODIGO_TOTAL_REMUNERATIVO
                || codigoId == CODIGO_TOTAL_NO_REMUNERATIVO
                || codigoId == CODIGO_TOTAL_DEDUCCIONES || codigoId == CODIGO_NETO);
    }

    private BigDecimal importe(List<ItemReciboView> items, int codigoId, BigDecimal defaultValue) {
        return items.stream()
                .filter(item -> item.codigoId() != null && item.codigoId() == codigoId)
                .map(item -> item.importe() == null ? BigDecimal.ZERO : item.importe())
                .findFirst().orElse(defaultValue)
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }

    private BigDecimal sumar(List<Linea> lineas) {
        return lineas.stream()
                .map(Linea::importe)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, java.math.RoundingMode.HALF_UP);
    }

    private ReciboContenido conNumero(ReciboContenido contenido, String numero) {
        return new ReciboContenido(contenido.anho(), contenido.mes(), contenido.tipo(), numero,
                contenido.empleador(), contenido.trabajador(), contenido.periodo(),
                contenido.remunerativos(), contenido.noRemunerativos(), contenido.deducciones(),
                contenido.contribuciones(), contenido.totalRemunerativo(),
                contenido.totalNoRemunerativo(), contenido.totalDeduccion(),
                contenido.totalContribuciones(), contenido.neto(), contenido.costoTotalEmpleador());
    }

    private String serializar(ReciboContenido contenido) {
        try {
            return objectMapper.writeValueAsString(contenido);
        } catch (JacksonException e) {
            throw new ReciboException("No se pudo serializar el recibo");
        }
    }

    private String hash(String contenido) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(contenido.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new ReciboException("No se pudo calcular el hash del recibo");
        }
    }

    private String codigo() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase(Locale.ROOT);
    }

    private String numero(Integer anho, Integer mes, String tipo, int secuencia) {
        return String.format("R-%d%02d-%s-%05d", anho, mes, tipo, secuencia);
    }

    private String normalizarTipo(String tipo) {
        if (tipo == null || tipo.isBlank()) {
            return "MENSUAL";
        }
        String valor = tipo.trim().toUpperCase(Locale.ROOT);
        if (!List.of("MENSUAL", "SAC", "VACACIONES", "AJUSTE").contains(valor)) {
            throw new ReciboException("Tipo de recibo inválido: " + tipo);
        }
        return valor;
    }

    private String fecha(OffsetDateTime fecha) {
        return fecha == null ? "" : FECHA.format(fecha);
    }

    private String textoPeriodo(Integer anho, Integer mes) {
        return String.format("%02d/%d", mes, anho);
    }
}
