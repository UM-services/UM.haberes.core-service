package um.haberes.core.hexagonal.liquidaciones.afip.application.usecases;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.ArchivoAfip;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.LegajoOmitidoAfip;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.RegistroRegistral;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.RegistroRetencion;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.VarianteAfip;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.layout.RegistralLayout;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.model.layout.SicoreLayout;
import um.haberes.core.hexagonal.liquidaciones.afip.domain.ports.in.GenerarArchivoAfipUseCase;
import um.haberes.core.hexagonal.liquidaciones.item.application.service.ItemService;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.application.service.LiquidacionService;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion;
import um.haberes.core.hexagonal.personas.persona.domain.model.Persona;
import um.haberes.core.model.ActividadEntity;
import um.haberes.core.service.ActividadService;

/**
 * Genera los archivos AFIP replicando {@code frmGenSICORE} del legacy.
 *
 * <p>
 * Se diferencia del legacy en dos puntos deliberados:
 * </p>
 * <ul>
 *   <li>Un legajo sin persona, sin CUIL de 11 dígitos o sin actividad se <b>omite</b> y se
 *       informa en {@code omitidos}, en lugar de producir una línea inválida o cortar el
 *       proceso.</li>
 *   <li>La secuencia SICORE avanza sólo con los registros emitidos, por lo que no quedan
 *       huecos cuando hay omisiones.</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class GenerarArchivoAfipUseCaseImpl implements GenerarArchivoAfipUseCase {

    private static final int CODIGO_RETENCION_GANANCIAS = 81;
    private static final int CODIGO_DEVOLUCION_GANANCIAS = 88;
    private static final int CODIGO_DEVOLUCION_GANANCIAS_2 = 90;

    private static final int COMPROBANTE_RETENCION = 7;
    private static final int COMPROBANTE_DEVOLUCION = 8;

    private static final String CONVENIO_DOCENTE = "5555/55";
    private static final String CONVENIO_NO_DOCENTE = "0326/00";
    private static final long CATEGORIA_NO_DOCENTE = 26519L;

    private final ItemService itemService;
    private final LiquidacionService liquidacionService;
    private final ActividadService actividadService;

    @Override
    public ArchivoAfip generar(Integer anho, Integer mes, VarianteAfip variante) {
        validarPeriodo(anho, mes);
        VarianteAfip varianteSegura = variante == null ? VarianteAfip.SICORE : variante;
        return switch (varianteSegura) {
            case SICORE -> generarSicore(anho, mes);
            case REGISTRAL_DOCENTE -> generarRegistral(anho, mes, true);
            case REGISTRAL_NO_DOCENTE -> generarRegistral(anho, mes, false);
        };
    }

    private ArchivoAfip generarSicore(Integer anho, Integer mes) {
        LocalDate ultimoDia = YearMonth.of(anho, mes).atEndOfMonth();
        List<Item> items = new ArrayList<>();
        items.addAll(itemService.getItemsByCodigo(CODIGO_RETENCION_GANANCIAS, anho, mes));
        items.addAll(itemService.getItemsByCodigo(CODIGO_DEVOLUCION_GANANCIAS, anho, mes));
        items.addAll(itemService.getItemsByCodigo(CODIGO_DEVOLUCION_GANANCIAS_2, anho, mes));

        StringBuilder contenido = new StringBuilder();
        List<LegajoOmitidoAfip> omitidos = new ArrayList<>();
        int secuencia = 100;
        int cantidad = 0;

        for (Item item : items) {
            String cuil = cuil(item.getPersona());
            if (cuil == null) {
                omitidos.add(omitido(item.getLegajoId(), item.getPersona(),
                        "Sin persona o CUIL de 11 dígitos"));
                continue;
            }

            int codigoId = item.getCodigoId() == null ? 0 : item.getCodigoId();
            boolean retencion = codigoId == CODIGO_RETENCION_GANANCIAS;
            BigDecimal importe = absoluto(item.getImporte());

            RegistroRetencion registro = RegistroRetencion.builder()
                    .comprobante(retencion ? COMPROBANTE_RETENCION : COMPROBANTE_DEVOLUCION)
                    .fechaEmisionComp(ultimoDia)
                    .baseCalculo(retencion ? BigDecimal.ZERO : importe)
                    .fechaEmisionRet(ultimoDia)
                    .importeRetencion(importe)
                    .numeroDocumento(cuil)
                    .build();

            secuencia++;
            contenido.append(SicoreLayout.render(registro, secuencia)).append(SicoreLayout.FIN_LINEA);
            cantidad++;
        }

        return archivo(VarianteAfip.SICORE, anho, mes, contenido, cantidad, omitidos);
    }

    private ArchivoAfip generarRegistral(Integer anho, Integer mes, boolean docente) {
        List<Liquidacion> liquidaciones = liquidacionService.getLiquidacionesByPeriodo(anho, mes);
        Map<Long, ActividadEntity> actividades = actividadService.findAllByAnhoAndMes(anho, mes).stream()
                .filter(actividad -> actividad.getLegajoId() != null)
                .collect(Collectors.toMap(ActividadEntity::getLegajoId, Function.identity(),
                        (primera, segunda) -> primera));

        StringBuilder contenido = new StringBuilder();
        List<LegajoOmitidoAfip> omitidos = new ArrayList<>();
        int cantidad = 0;

        for (Liquidacion liquidacion : liquidaciones) {
            Persona persona = liquidacion.getPersona();
            String cuil = cuil(persona);
            if (cuil == null) {
                omitidos.add(omitido(liquidacion.getLegajoId(), persona,
                        "Sin persona o CUIL de 11 dígitos"));
                continue;
            }

            ActividadEntity actividad = actividades.get(liquidacion.getLegajoId());
            if (actividad == null) {
                omitidos.add(omitido(liquidacion.getLegajoId(), persona, "Sin actividad en el período"));
                continue;
            }

            boolean esDocente = Byte.valueOf((byte) 1).equals(actividad.getDocente());
            boolean esNoDocente = Byte.valueOf((byte) 0).equals(actividad.getDocente());
            if (docente ? !esDocente : !esNoDocente) {
                continue;
            }

            RegistroRegistral registro = RegistroRegistral.builder()
                    .cuil(cuil)
                    .codigoConvenioColectivoTrabajo(docente ? CONVENIO_DOCENTE : CONVENIO_NO_DOCENTE)
                    .categoriaProfesional(docente ? 0L : CATEGORIA_NO_DOCENTE)
                    .build();

            contenido.append(RegistralLayout.render(registro)).append(RegistralLayout.FIN_LINEA);
            cantidad++;
        }

        return archivo(docente ? VarianteAfip.REGISTRAL_DOCENTE : VarianteAfip.REGISTRAL_NO_DOCENTE,
                anho, mes, contenido, cantidad, omitidos);
    }

    private ArchivoAfip archivo(VarianteAfip variante, Integer anho, Integer mes, StringBuilder contenido,
            int cantidad, List<LegajoOmitidoAfip> omitidos) {
        List<String> advertencias = omitidos.isEmpty()
                ? List.of()
                : List.of(omitidos.size() + " legajo(s) omitido(s) por datos incompletos.");
        return ArchivoAfip.builder()
                .variante(variante)
                .nombreArchivo(variante.getSlug() + "-" + anho + "-" + String.format("%02d", mes) + ".txt")
                .contenido(contenido.toString().getBytes(SicoreLayout.CHARSET_ANSI))
                .cantidad(cantidad)
                .omitidos(omitidos)
                .advertencias(advertencias)
                .build();
    }

    private void validarPeriodo(Integer anho, Integer mes) {
        if (anho == null || anho < 2000 || anho > 2100) {
            throw new IllegalArgumentException("Año inválido: " + anho);
        }
        if (mes == null || mes < 1 || mes > 12) {
            throw new IllegalArgumentException("Mes inválido: " + mes);
        }
    }

    private String cuil(Persona persona) {
        if (persona == null || persona.getCuil() == null) {
            return null;
        }
        String digitos = persona.getCuil().replaceAll("\\D", "");
        return digitos.length() == 11 ? digitos : null;
    }

    private BigDecimal absoluto(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor.abs();
    }

    private LegajoOmitidoAfip omitido(Long legajoId, Persona persona, String motivo) {
        String apellidoNombre = persona == null
                ? ""
                : (persona.getApellido() + ", " + persona.getNombre()).trim();
        return LegajoOmitidoAfip.builder()
                .legajoId(legajoId)
                .apellidoNombre(apellidoNombre)
                .motivo(motivo)
                .build();
    }
}
