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
import um.haberes.core.hexagonal.configuracion.empresa.application.service.EmpresaService;
import um.haberes.core.hexagonal.configuracion.empresa.domain.model.Empresa;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.service.CargoLiquidacionService;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.application.service.ContribucionCalculoService;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ContribucionLegajo;
import um.haberes.core.hexagonal.liquidaciones.item.application.service.ItemService;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.application.service.ItemDetalleService;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.model.ItemDetalle;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.application.service.LiquidacionService;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion;
import um.haberes.core.hexagonal.liquidaciones.recibo.application.exception.ReciboException;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.Recibo;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ReciboContenido;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ReciboContenido.Empleador;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ReciboContenido.Linea;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ReciboContenido.Periodo;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ReciboContenido.Trabajador;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.ReciboEvento;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ReciboEventoRepository;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ReciboRepository;
import um.haberes.core.model.CodigoGrupoEntity;
import um.haberes.core.model.ControlEntity;
import um.haberes.core.service.CodigoGrupoService;
import um.haberes.core.service.ControlService;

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
    private final EmpresaService empresaService;
    private final LiquidacionService liquidacionService;
    private final ControlService controlService;
    private final ItemService itemService;
    private final ItemDetalleService itemDetalleService;
    private final CodigoGrupoService codigoGrupoService;
    private final ContribucionCalculoService contribucionCalculoService;
    private final CargoLiquidacionService cargoLiquidacionService;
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
        Liquidacion liquidacion = liquidacionService
                .getLiquidacionesByPeriodoLegajo(anho, mes, legajoId, 0)
                .stream().findFirst()
                .orElseThrow(() -> new ReciboException(
                        "No hay liquidación para el legajo " + legajoId + " en " + textoPeriodo(anho, mes)));
        Empresa empresa = empresaService.findActual()
                .orElseThrow(() -> new ReciboException("Configure la empresa emisora antes de emitir recibos"));
        ControlEntity control = controlService.findByPeriodo(anho, mes);
        List<Item> items = itemService.getItemsByLegajo(legajoId, anho, mes);
        if (items.isEmpty()) {
            throw new ReciboException("El legajo " + legajoId + " no tiene items en el período");
        }
        List<ItemDetalle> detalles = itemDetalleService.findAll(legajoId, anho, mes);
        if (detalles.isEmpty()) {
            detalles = itemDetalleService.generar(legajoId, anho, mes);
        }
        Map<Integer, ItemDetalle> traza = detalles.stream()
                .collect(Collectors.toMap(ItemDetalle::getCodigoId, detalle -> detalle, (a, b) -> a));
        Map<Integer, CodigoGrupoEntity> grupos = codigoGrupoService.findAll().stream()
                .collect(Collectors.toMap(CodigoGrupoEntity::getCodigoId, grupo -> grupo, (a, b) -> a));

        List<Linea> remunerativos = new ArrayList<>();
        List<Linea> noRemunerativos = new ArrayList<>();
        List<Linea> deducciones = new ArrayList<>();
        for (Item item : items) {
            if (esTotal(item.getCodigoId())) {
                continue;
            }
            CodigoGrupoEntity grupo = grupos.get(item.getCodigoId());
            if (grupo == null) {
                continue;
            }
            String seccion = seccion(grupo);
            if (seccion == null) {
                continue;
            }
            Linea linea = linea(seccion, item, traza.get(item.getCodigoId()));
            if (SECCION_REMUNERATIVO.equals(seccion)) {
                remunerativos.add(linea);
            } else if (SECCION_NO_REMUNERATIVO.equals(seccion)) {
                noRemunerativos.add(linea);
            } else {
                deducciones.add(linea);
            }
        }

        ContribucionLegajo contribucion = contribucionCalculoService
                .calcular(anho, mes, List.of(legajoId)).stream().findFirst().orElse(null);
        List<Linea> contribuciones = contribucion == null ? List.of()
                : contribucion.lineas().stream()
                        .map(linea -> new Linea(SECCION_CONTRIBUCION, linea.codigo(), linea.nombre(),
                                BigDecimal.ONE, "U", linea.base(), linea.tasa(), linea.importe(),
                                linea.rubro() == null ? null : linea.rubro().name()))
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
                new Empleador(empresa.getRazonSocial(), empresa.getCuit(), empresa.getDomicilio(),
                        empresa.getLocalidad()),
                trabajador(liquidacion, legajoId, anho, mes),
                periodo(control),
                remunerativos, noRemunerativos, deducciones, contribuciones,
                totalRemunerativo, totalNoRemunerativo, totalDeduccion, totalContribuciones,
                neto, costoTotalEmpleador);
    }

    private Trabajador trabajador(Liquidacion liquidacion, Long legajoId, Integer anho, Integer mes) {
        var persona = liquidacion.getPersona();
        String nombre = persona == null ? "" : persona.getApellidoNombre();
        String cuil = persona == null ? "" : persona.getCuil();
        String documento = persona == null || persona.getDocumento() == null ? ""
                : persona.getDocumento().toPlainString();
        String fechaIngreso = persona == null ? "" : fecha(persona.getAltaAdministrativa() != null
                ? persona.getAltaAdministrativa() : persona.getAltaDocente());
        String categoria = cargoLiquidacionService.findAllByLegajo(legajoId, anho, mes).stream()
                .map(CargoLiquidacion::getCategoriaNombre)
                .filter(valor -> valor != null && !valor.isBlank())
                .findFirst().orElse("");
        return new Trabajador(legajoId, cuil, documento, nombre, categoria, fechaIngreso, "");
    }

    private Periodo periodo(ControlEntity control) {
        return new Periodo(fecha(control.getFechaDesde()), fecha(control.getFechaHasta()),
                fecha(control.getFechaPago()), fecha(control.getFechaDeposito()));
    }

    private Linea linea(String seccion, Item item, ItemDetalle detalle) {
        BigDecimal cantidad = detalle == null ? BigDecimal.ONE : detalle.getCantidad();
        String unidad = detalle == null ? "U" : detalle.getUnidad();
        BigDecimal base = detalle == null ? item.getImporte() : detalle.getBaseCalculo();
        BigDecimal porcentaje = detalle == null ? null : detalle.getPorcentaje();
        return new Linea(seccion, String.valueOf(item.getCodigoId()),
                item.getCodigoNombre(), cantidad, unidad, base, porcentaje, item.getImporte(), null);
    }

    private String seccion(CodigoGrupoEntity grupo) {
        if (grupo.getRemunerativo() != null && grupo.getRemunerativo() == 1) {
            return SECCION_REMUNERATIVO;
        }
        if (grupo.getNoRemunerativo() != null && grupo.getNoRemunerativo() == 1) {
            return SECCION_NO_REMUNERATIVO;
        }
        if (grupo.getDeduccion() != null && grupo.getDeduccion() == 1) {
            return SECCION_DEDUCCION;
        }
        return null;
    }

    private boolean esTotal(Integer codigoId) {
        return codigoId != null && (codigoId == CODIGO_TOTAL_REMUNERATIVO
                || codigoId == CODIGO_TOTAL_NO_REMUNERATIVO
                || codigoId == CODIGO_TOTAL_DEDUCCIONES || codigoId == CODIGO_NETO);
    }

    private BigDecimal importe(List<Item> items, int codigoId, BigDecimal defaultValue) {
        return items.stream()
                .filter(item -> item.getCodigoId() != null && item.getCodigoId() == codigoId)
                .map(item -> item.getImporte() == null ? BigDecimal.ZERO : item.getImporte())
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
