package um.haberes.core.hexagonal.liquidaciones.contribucion.application.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.liquidaciones.contribucion.application.exception.ControlContribucionException;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ControlContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.RubroContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.TipoContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.out.ControlContribucionRepository;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.out.ControlPeriodoPort;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.ports.out.ControlPeriodoPort.ControlPeriodoSnapshot;
import um.haberes.core.util.Periodo;

@Service
@RequiredArgsConstructor
public class ControlContribucionService {

    private static final Set<Integer> BASES_VALIDAS = Set.of(1, 4, 5, 8, 9, 10);

    private final ControlContribucionRepository repository;
    private final ControlPeriodoPort controlPeriodoPort;

    public List<ControlContribucion> findAll(Integer anho, Integer mes) {
        validarPeriodo(anho, mes);
        return repository.findAllByPeriodo(anho, mes);
    }

    @Transactional
    public List<ControlContribucion> replace(Integer anho, Integer mes,
            List<ControlContribucion> filas) {
        validarPeriodo(anho, mes);
        List<ControlContribucion> normalizadas = normalizar(anho, mes, filas);
        List<String> errores = validar(normalizadas);
        if (!errores.isEmpty()) {
            throw new ControlContribucionException(String.join(" | ", errores));
        }
        return repository.replace(anho, mes, normalizadas);
    }

    @Transactional
    public List<ControlContribucion> seed(Integer anho, Integer mes, boolean sobrescribir) {
        validarPeriodo(anho, mes);
        verificarSobrescritura(anho, mes, sobrescribir);
        ControlPeriodoSnapshot control = controlPeriodoPort.find(anho, mes)
                .orElseThrow(() -> new ControlContribucionException(
                        "No existe el control del período " + textoPeriodo(anho, mes)
                                + "; cárguelo antes de sembrar las contribuciones."));
        return replace(anho, mes, semilla(anho, mes, control));
    }

    @Transactional
    public List<ControlContribucion> copiar(Integer anho, Integer mes, boolean sobrescribir) {
        validarPeriodo(anho, mes);
        verificarSobrescritura(anho, mes, sobrescribir);
        Periodo anterior = Periodo.prevMonth(anho, mes);
        List<ControlContribucion> origen = repository.findAllByPeriodo(anterior.getAnho(),
                anterior.getMes());
        if (origen.isEmpty()) {
            throw new ControlContribucionException("No hay contribuciones en el período anterior "
                    + textoPeriodo(anterior.getAnho(), anterior.getMes()) + ".");
        }
        List<ControlContribucion> copia = origen.stream()
                .map(fila -> copiar(fila, anho, mes))
                .toList();
        return replace(anho, mes, copia);
    }

    /** Valida una lista sin persistirla; el frontend la usa para la vista previa. */
    public List<String> validar(Integer anho, Integer mes, List<ControlContribucion> filas) {
        validarPeriodo(anho, mes);
        return validar(normalizar(anho, mes, filas));
    }

    private void validarPeriodo(Integer anho, Integer mes) {
        if (anho == null || anho < 2000 || anho > 2100) {
            throw new ControlContribucionException("El año debe estar entre 2000 y 2100");
        }
        if (mes == null || mes < 1 || mes > 12) {
            throw new ControlContribucionException("El mes debe estar entre 1 y 12");
        }
    }

    private void verificarSobrescritura(Integer anho, Integer mes, boolean sobrescribir) {
        if (!sobrescribir && !repository.findAllByPeriodo(anho, mes).isEmpty()) {
            throw new ControlContribucionException("El período " + textoPeriodo(anho, mes)
                    + " ya tiene contribuciones; confirme para reemplazarlas.");
        }
    }

    private List<ControlContribucion> normalizar(Integer anho, Integer mes,
            List<ControlContribucion> filas) {
        if (filas == null) {
            return List.of();
        }
        List<ControlContribucion> normalizadas = new ArrayList<>();
        for (ControlContribucion fila : filas) {
            if (fila == null) {
                continue;
            }
            normalizadas.add(ControlContribucion.builder()
                    .anho(anho)
                    .mes(mes)
                    .codigo(limpiar(fila.getCodigo()).toUpperCase(Locale.ROOT))
                    .nombre(limpiar(fila.getNombre()))
                    .baseAfip(fila.getBaseAfip() == null || fila.getBaseAfip() == 0
                            ? null : fila.getBaseAfip())
                    .tasa(zero(fila.getTasa()))
                    .importeFijo(zero(fila.getImporteFijo()))
                    .tipo(fila.getTipo() == null ? TipoContribucion.LEGAL : fila.getTipo())
                    .rubro(fila.getRubro() == null ? RubroContribucion.OTRO : fila.getRubro())
                    .orden(fila.getOrden() == null ? 0 : fila.getOrden())
                    .activo(fila.getActivo() == null ? (byte) 1 : fila.getActivo())
                    .observacion(limpiar(fila.getObservacion()))
                    .build());
        }
        return normalizadas;
    }

    private List<String> validar(List<ControlContribucion> filas) {
        List<String> errores = new ArrayList<>();
        if (filas.isEmpty()) {
            errores.add("Debe cargar al menos una contribución");
            return errores;
        }
        Set<String> codigos = new HashSet<>();
        boolean hayActiva = false;
        for (int i = 0; i < filas.size(); i++) {
            ControlContribucion fila = filas.get(i);
            String prefijo = "Fila " + (i + 1) + ": ";
            if (fila.getCodigo().isBlank()) {
                errores.add(prefijo + "el código es obligatorio");
            } else if (!fila.getCodigo().matches("[A-Z0-9_]{1,10}")) {
                errores.add(prefijo + "el código debe tener hasta 10 caracteres A-Z, 0-9 o _");
            }
            if (!codigos.add(fila.getCodigo())) {
                errores.add(prefijo + "el código " + fila.getCodigo() + " está repetido");
            }
            if (fila.getNombre().isBlank()) {
                errores.add(prefijo + "el nombre es obligatorio");
            } else if (fila.getNombre().length() > 100) {
                errores.add(prefijo + "el nombre supera los 100 caracteres");
            }
            if (fila.getBaseAfip() != null && !BASES_VALIDAS.contains(fila.getBaseAfip())) {
                errores.add(prefijo + "la base AFIP debe ser 1, 4, 5, 8, 9, 10 o fija");
            }
            if (fila.getTasa().compareTo(BigDecimal.ZERO) < 0
                    || fila.getTasa().compareTo(new BigDecimal("100")) > 0) {
                errores.add(prefijo + "la tasa debe estar entre 0 y 100");
            }
            if (fila.getImporteFijo().compareTo(BigDecimal.ZERO) < 0) {
                errores.add(prefijo + "el importe fijo no puede ser negativo");
            }
            if (fila.getTasa().compareTo(BigDecimal.ZERO) > 0 && fila.getBaseAfip() == null) {
                errores.add(prefijo + "si la tasa es mayor a 0, debe indicar la base AFIP");
            }
            if (fila.getOrden() < 0) {
                errores.add(prefijo + "el orden no puede ser negativo");
            }
            if (fila.getActivo() != 0 && fila.getActivo() != 1) {
                errores.add(prefijo + "activo debe ser 0 o 1");
            }
            if (fila.getActivo() == 1) {
                hayActiva = true;
            }
        }
        if (!hayActiva) {
            errores.add("Debe quedar al menos una contribución activa");
        }
        return errores;
    }

    private List<ControlContribucion> semilla(Integer anho, Integer mes,
            ControlPeriodoSnapshot control) {
        List<ControlContribucion> filas = new ArrayList<>();
        filas.add(fila(anho, mes, "JUBPAT", "Jubilación patronal", 1, control.jubilpat(),
                BigDecimal.ZERO, TipoContribucion.LEGAL, RubroContribucion.SEGURIDAD_SOCIAL,
                10, (byte) 1, "Seed desde Control del período"));
        filas.add(fila(anho, mes, "INSSJP", "INSSJP patronal", 5, control.inssjpat(),
                BigDecimal.ZERO, TipoContribucion.LEGAL, RubroContribucion.INSSJP,
                20, (byte) 1, "Seed desde Control del período"));
        filas.add(fila(anho, mes, "OSOCPAT", "Obra social patronal", 8, control.osocipat(),
                BigDecimal.ZERO, TipoContribucion.LEGAL, RubroContribucion.OBRA_SOCIAL,
                30, (byte) 1, "Seed desde Control del período"));
        filas.add(fila(anho, mes, "ANSAL", "ANSAL patronal", 1, control.ansalpat(),
                BigDecimal.ZERO, TipoContribucion.LEGAL, RubroContribucion.SEGURIDAD_SOCIAL,
                40, (byte) 1, "Seed desde Control del período"));
        filas.add(fila(anho, mes, "FSR", "Fondo solidario / salario familiar", 8,
                control.salfapat(), BigDecimal.ZERO, TipoContribucion.LEGAL,
                RubroContribucion.SEGURIDAD_SOCIAL, 50, (byte) 1,
                "Seed desde Control del período"));
        filas.add(fila(anho, mes, "ART", "ART (LRT)", 9, BigDecimal.ZERO, BigDecimal.ZERO,
                TipoContribucion.LEGAL, RubroContribucion.ART, 60, (byte) 1,
                "Cargar la tasa de ART del período"));
        filas.add(fila(anho, mes, "SCVO", "Seguro colectivo de vida obligatorio", null,
                BigDecimal.ZERO, BigDecimal.ZERO, TipoContribucion.LEGAL, RubroContribucion.OTRO,
                70, (byte) 1, "Cargar el importe fijo si corresponde"));
        filas.add(fila(anho, mes, "SIND", "Contribución sindical patronal", null,
                BigDecimal.ZERO, BigDecimal.ZERO, TipoContribucion.CONVENCIONAL,
                RubroContribucion.SINDICAL, 80, (byte) 0, "Activar si corresponde"));
        filas.add(fila(anho, mes, "CAMARA", "Contribución cámara empresaria", null,
                BigDecimal.ZERO, BigDecimal.ZERO, TipoContribucion.CONVENCIONAL,
                RubroContribucion.CAMARA, 90, (byte) 0, "Activar si corresponde"));
        return filas;
    }

    private ControlContribucion fila(Integer anho, Integer mes, String codigo, String nombre,
            Integer baseAfip, BigDecimal tasa, BigDecimal importeFijo, TipoContribucion tipo,
            RubroContribucion rubro, Integer orden, Byte activo, String observacion) {
        return ControlContribucion.builder()
                .anho(anho)
                .mes(mes)
                .codigo(codigo)
                .nombre(nombre)
                .baseAfip(baseAfip)
                .tasa(tasa)
                .importeFijo(importeFijo)
                .tipo(tipo)
                .rubro(rubro)
                .orden(orden)
                .activo(activo)
                .observacion(observacion)
                .build();
    }

    private ControlContribucion copiar(ControlContribucion origen, Integer anho, Integer mes) {
        return ControlContribucion.builder()
                .anho(anho)
                .mes(mes)
                .codigo(origen.getCodigo())
                .nombre(origen.getNombre())
                .baseAfip(origen.getBaseAfip())
                .tasa(origen.getTasa())
                .importeFijo(origen.getImporteFijo())
                .tipo(origen.getTipo())
                .rubro(origen.getRubro())
                .orden(origen.getOrden())
                .activo(origen.getActivo())
                .observacion(origen.getObservacion())
                .build();
    }

    private BigDecimal zero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String limpiar(String value) {
        return value == null ? "" : value.trim();
    }

    private String textoPeriodo(Integer anho, Integer mes) {
        return String.format("%02d/%d", mes, anho);
    }
}
