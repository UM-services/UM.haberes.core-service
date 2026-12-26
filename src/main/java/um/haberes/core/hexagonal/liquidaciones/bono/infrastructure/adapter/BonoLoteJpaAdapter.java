package um.haberes.core.hexagonal.liquidaciones.bono.infrastructure.adapter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.cursos.cargo_tipo.domain.ports.in.GetCargoTipoByIdUseCase;
import um.haberes.core.hexagonal.cursos.curso.domain.ports.in.GetCursoByIdUseCase;
import um.haberes.core.hexagonal.cursos.curso_cargo.domain.ports.in.GetAllCursoCargosByLegajoIdsAndPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.in.GetLiquidacionAdicionalUseCase;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in.GetAntiguedadesByLegajoIdsUseCase;
import um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.ports.in.GetIndiceAntiguedadUseCase;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.model.BonoLote;
import um.haberes.core.hexagonal.liquidaciones.bono.domain.ports.out.BonoLoteDataPort;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in.CargoClaseDetalleUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargoLiquidacionesByLegajoIdsAndPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetCategoriaByCategoriaIdUseCase;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.ports.in.GetCodigoByIdUseCase;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.ports.in.GetCodigoGrupoUseCase;
import um.haberes.core.hexagonal.liquidaciones.control.domain.ports.in.GetControlByPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemsByLegajoIdsAndPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.legajo_banco.domain.ports.in.LegajoBancoUseCase;
import um.haberes.core.hexagonal.liquidaciones.legajo_control.domain.ports.in.LegajoControlQueryUseCase;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetAllDependenciasUseCase;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetDependenciaByIdUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetContactosByLegajoIdsUseCase;
import um.haberes.core.hexagonal.personas.persona.domain.ports.in.GetPersonasByLegajoIdsUseCase;

/**
 * Lee de una sola vez todo el lote de bonos de una dependencia.
 *
 * <p>Antes el reporte pedía por HTTP cada agregado de cada legajo (persona, antigüedad, items,
 * cursos, cargos, clases, adicionales, banco, contacto y control) y repetía los catálogos en
 * todas las llamadas. Acá se resuelve con consultas {@code IN} por agregado y se arman los
 * catálogos una única vez. Es un adaptador de lectura: no escribe nada.</p>
 */
@Component
@RequiredArgsConstructor
public class BonoLoteJpaAdapter implements BonoLoteDataPort {

    private static final Integer CODIGO_981 = 981;
    private static final Integer NIVEL_ETEC = 2;
    private static final Byte ACTIVO = 1;

    private final GetPersonasByLegajoIdsUseCase getPersonasByLegajoIdsUseCase;
    private final GetAntiguedadesByLegajoIdsUseCase getAntiguedadesByLegajoIdsUseCase;
    private final GetItemsByLegajoIdsAndPeriodoUseCase getItemsByLegajoIdsAndPeriodoUseCase;
    private final GetAllCursoCargosByLegajoIdsAndPeriodoUseCase getAllCursoCargosByLegajoIdsAndPeriodoUseCase;
    private final GetCargoLiquidacionesByLegajoIdsAndPeriodoUseCase getCargoLiquidacionesByLegajoIdsAndPeriodoUseCase;
    private final GetLiquidacionAdicionalUseCase getLiquidacionAdicionalUseCase;
    private final GetContactosByLegajoIdsUseCase getContactosByLegajoIdsUseCase;
    private final LegajoControlQueryUseCase legajoControlQueryUseCase;
    private final LegajoBancoUseCase legajoBancoUseCase;
    private final CargoClaseDetalleUseCase cargoClaseDetalleUseCase;
    private final GetControlByPeriodoUseCase controlService;
    private final GetAllDependenciasUseCase getAllDependenciasUseCase;
    private final GetDependenciaByIdUseCase dependenciaUseCase;
    private final GetCodigoByIdUseCase getCodigoByIdUseCase;
    private final GetCodigoGrupoUseCase getCodigoGrupoUseCase;
    private final GetIndiceAntiguedadUseCase getIndiceAntiguedadUseCase;
    private final GetCursoByIdUseCase getCursoByIdUseCase;
    private final GetCargoTipoByIdUseCase getCargoTipoByIdUseCase;
    private final GetCategoriaByCategoriaIdUseCase getCategoriaByCategoriaIdUseCase;

    @Override
    public BonoLote cargar(List<Long> legajoIds, Integer anho, Integer mes, Integer dependenciaId,
                           String salida) {
        if (legajoIds == null || legajoIds.isEmpty()) {
            return new BonoLote(anho, mes, dependenciaId, salida, control(anho, mes), catalogo(), List.of());
        }

        var personas = getPersonasByLegajoIdsUseCase.getPersonasByLegajoIds(legajoIds).stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(p -> p.getLegajoId(), p -> p, (a, b) -> a));
        var antiguedades = getAntiguedadesByLegajoIdsUseCase.findByLegajoIdsAndPeriodo(legajoIds, anho, mes).stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(a -> a.getLegajoId(), a -> a, (a, b) -> a));
        var items = group(getItemsByLegajoIdsAndPeriodoUseCase.getItemsByLegajoIdsAndPeriodo(legajoIds, anho, mes),
                i -> i.getLegajoId());
        var cursosPeriodo = getAllCursoCargosByLegajoIdsAndPeriodoUseCase
                .getAllCursoCargosByLegajoIdsAndPeriodo(legajoIds, anho, mes);
        Comparator<Object> cursoOrder = cursoOrder();
        var cursos = group(cursosPeriodo.stream().sorted(cursoOrder).toList(), c -> c.getLegajoId());
        var cursosEtec = group(cursosPeriodo.stream()
                .filter(c -> {
                    var curso = c.getCursoId() == null ? null
                            : getCursoByIdUseCase.getCursoById(c.getCursoId()).orElse(null);
                    return curso != null && NIVEL_ETEC.equals(curso.getNivelId());
                })
                .sorted(cursoOrder).toList(), c -> c.getLegajoId());
        var cargos = group(getCargoLiquidacionesByLegajoIdsAndPeriodoUseCase
                .getCargoLiquidacionesByLegajoIdsAndPeriodo(legajoIds, anho, mes), c -> c.getLegajoId());
        var clases = group(cargoClaseDetalleUseCase.findAllByLegajoIdsAndPeriodo(legajoIds, anho, mes),
                c -> c.getLegajoId());
        var adicionales = group(getLiquidacionAdicionalUseCase.findAllByLegajoIdsAndPeriodo(legajoIds, anho, mes),
                a -> a.getLegajoId());
        var bancos = legajoBancoUseCase.findAllByLegajoIdsAndPeriodoAndResto(legajoIds, anho, mes, ACTIVO).stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(b -> b.getLegajoId(), b -> b, (a, b) -> a));
        var controles = legajoControlQueryUseCase.findByLegajoIdsAndPeriodo(legajoIds, anho, mes).stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(c -> c.getLegajoId(), c -> c, (a, b) -> a));
        var contactos = getContactosByLegajoIdsUseCase.getContactosByLegajoIds(legajoIds).stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(c -> c.getLegajoId(), c -> c, (a, b) -> a));

        List<BonoLote.Legajo> legajos = new ArrayList<>(legajoIds.size());
        for (Long legajoId : legajoIds) {
            var legajoControl = controles.get(legajoId);
            var contacto = contactos.get(legajoId);
            legajos.add(new BonoLote.Legajo(legajoId,
                    persona(personas.get(legajoId)),
                    antiguedad(antiguedades.get(legajoId)),
                    indices(legajoId, anho, mes),
                    bancos.get(legajoId) == null ? null : bancos.get(legajoId).getCbu(),
                    items.getOrDefault(legajoId, List.of()).stream()
                            .map(item -> new BonoLote.Item(item.getCodigoId(), item.getImporte()))
                            .toList(),
                    cursos.getOrDefault(legajoId, List.of()).stream().map(c -> curso(c)).toList(),
                    cursosEtec.getOrDefault(legajoId, List.of()).stream().map(c -> curso(c)).toList(),
                    cargos.getOrDefault(legajoId, List.of()).stream().filter(this::docente)
                            .map(c -> cargo(c)).toList(),
                    cargos.getOrDefault(legajoId, List.of()).stream().filter(this::noDocente)
                            .map(c -> cargo(c)).toList(),
                    clases.getOrDefault(legajoId, List.of()).stream().map(c -> clase(c)).toList(),
                    adicionales.getOrDefault(legajoId, List.of()).stream()
                            .map(a -> new BonoLote.Adicional(a.getDependenciaId(), a.getAdicional()))
                            .toList(),
                    contacto == null ? null : contacto.getMailInstitucional(),
                    legajoControl == null ? null : legajoControl.getLegajoControlId(),
                    legajoControl != null && valor(legajoControl.getBonoEnviado()) == ACTIVO));
        }
        return new BonoLote(anho, mes, dependenciaId, salida, control(anho, mes), catalogo(), legajos);
    }

    private BonoLote.Control control(Integer anho, Integer mes) {
        return controlService.findByPeriodoOpcional(anho, mes)
                .map(control -> new BonoLote.Control(control.getFechaDesde(), control.getFechaHasta(),
                        control.getFechaPago(), control.getFechaDeposito(), control.getAporteJubilatorio()))
                .orElse(null);
    }

    private BonoLote.Catalogo catalogo() {
        List<BonoLote.Dependencia> dependencias = getAllDependenciasUseCase.getAllDependencias().stream()
                .filter(Objects::nonNull)
                .filter(dependencia -> dependencia.getDependenciaId() != null)
                .map(dependencia -> new BonoLote.Dependencia(dependencia.getDependenciaId(),
                        dependencia.getAcronimo()))
                .toList();
        return new BonoLote.Catalogo(dependencias, codigo981(),
                grupos(getCodigoGrupoUseCase.findAllByRemunerativo(ACTIVO)),
                grupos(getCodigoGrupoUseCase.findAllByNoRemunerativo(ACTIVO)),
                grupos(getCodigoGrupoUseCase.findAllByDeduccion(ACTIVO)));
    }

    private BonoLote.Codigo codigo981() {
        return getCodigoByIdUseCase.getCodigoById(CODIGO_981)
                .map(codigo -> new BonoLote.Codigo(codigo.getCodigoId(), codigo.getNombre()))
                .orElse(null);
    }

    private List<BonoLote.Grupo> grupos(List<?> grupos) {
        if (grupos == null) return List.of();
        return grupos.stream().filter(Objects::nonNull).map(obj -> {
            var grupo = (um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo) obj;
            var codigo = grupo.getCodigo();
            return new BonoLote.Grupo(
                    grupo.getCodigoId() != null ? grupo.getCodigoId()
                            : codigo == null ? null : codigo.getCodigoId(),
                    codigo == null ? null : codigo.getNombre());
        }).toList();
    }

    private BonoLote.Persona persona(Object obj) {
        if (obj == null) return null;
        var persona = (um.haberes.core.hexagonal.personas.persona.domain.model.Persona) obj;
        return new BonoLote.Persona(persona.getLegajoId(), persona.getApellido(), persona.getNombre(),
                persona.getDocumento() == null ? null : persona.getDocumento().toString(),
                persona.getCuil(), persona.getDependenciaId(), persona.getAltaAdministrativa());
    }

    private BonoLote.Antiguedad antiguedad(Object obj) {
        if (obj == null) return null;
        var antiguedad = (um.haberes.core.hexagonal.liquidaciones.antiguedad.domain.model.Antiguedad) obj;
        return new BonoLote.Antiguedad(antiguedad.getMesesDocentes(), antiguedad.getMesesAdministrativos());
    }

    private List<BigDecimal> indices(Long legajoId, Integer anho, Integer mes) {
        try {
            List<BigDecimal> indices = getIndiceAntiguedadUseCase.indiceAntiguedad(legajoId, anho, mes);
            return indices == null ? List.of() : indices;
        } catch (RuntimeException e) {
            return List.of();
        }
    }

    private boolean docente(Object obj) {
        var categoria = categoria(obj);
        return categoria != null && valor(categoria.getDocente()) == ACTIVO;
    }

    private boolean noDocente(Object obj) {
        var categoria = categoria(obj);
        return categoria != null && valor(categoria.getNoDocente()) == ACTIVO;
    }

    private um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria categoria(Object obj) {
        var cargo = (um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion) obj;
        if (cargo.getCategoriaId() == null) return null;
        try {
            return getCategoriaByCategoriaIdUseCase.getCategoriaByCategoriaId(cargo.getCategoriaId()).orElse(null);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private Comparator<Object> cursoOrder() {
        return Comparator
                .comparing((Object obj) -> {
                    var cargo = (um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo) obj;
                    var curso = cargo.getCursoId() == null ? null
                            : getCursoByIdUseCase.getCursoById(cargo.getCursoId()).orElse(null);
                    return curso == null ? null : curso.getFacultadId();
                }, Comparator.nullsLast(Integer::compareTo))
                .thenComparing((Object obj) -> {
                    var cargo = (um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo) obj;
                    var curso = cargo.getCursoId() == null ? null
                            : getCursoByIdUseCase.getCursoById(cargo.getCursoId()).orElse(null);
                    return curso == null ? null : curso.getGeograficaId();
                }, Comparator.nullsLast(Integer::compareTo))
                .thenComparing((Object obj) ->
                        ((um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo) obj).getCargoTipoId(),
                        Comparator.nullsLast(Integer::compareTo))
                .thenComparing((Object obj) -> {
                    var cargo = (um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo) obj;
                    var curso = cargo.getCursoId() == null ? null
                            : getCursoByIdUseCase.getCursoById(cargo.getCursoId()).orElse(null);
                    return curso == null ? null : curso.getNombre();
                }, Comparator.nullsLast(String::compareTo));
    }

    private BonoLote.CursoCargo curso(Object obj) {
        var cargo = (um.haberes.core.hexagonal.cursos.curso_cargo.domain.model.CursoCargo) obj;
        var curso = cargo.getCursoId() == null ? null
                : getCursoByIdUseCase.getCursoById(cargo.getCursoId()).orElse(null);
        var cargoTipo = cargo.getCargoTipoId() == null ? null
                : getCargoTipoByIdUseCase.getCargoTipoById(cargo.getCargoTipoId()).orElse(null);
        return new BonoLote.CursoCargo(
                cargoTipo == null ? null : cargoTipo.getNombre(),
                curso == null ? null : curso.getNombre(),
                curso == null ? null : curso.getFacultadId(),
                valor(cargo.getDesarraigo()),
                curso == null ? 0 : valor(curso.getAnual()),
                curso == null ? 0 : valor(curso.getSemestre1()),
                curso == null ? 0 : valor(curso.getSemestre2()),
                cargo.getHorasSemanales());
    }

    private BonoLote.CargoLiquidado cargo(Object obj) {
        var cargo = (um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion) obj;
        var categoria = categoria(obj);
        return new BonoLote.CargoLiquidado(
                acronimoDependencia(cargo.getDependenciaId()),
                categoria == null ? cargo.getCategoriaNombre() : categoria.getNombre(),
                cargo.getCategoriaBasico(), cargo.getHorasJornada(), cargo.getJornada());
    }

    private String acronimoDependencia(Integer dependenciaId) {
        if (dependenciaId == null) return null;
        try {
            return dependenciaUseCase.getDependenciaById(dependenciaId)
                    .map(dependencia -> dependencia.getAcronimo()).orElse(null);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private BonoLote.Clase clase(Object obj) {
        var detalle = (um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetalle) obj;
        return new BonoLote.Clase(
                detalle.getDependencia() == null ? null : detalle.getDependencia().getAcronimo(),
                detalle.getCargoClase() == null || detalle.getCargoClase().getClase() == null ? null
                        : detalle.getCargoClase().getClase().getNombre(),
                detalle.getCargoClase() == null ? null : detalle.getCargoClase().getNombre(),
                detalle.getCargoClasePeriodo() == null ? null
                        : detalle.getCargoClasePeriodo().getDescripcion(),
                detalle.getCargoClasePeriodo() == null
                        || detalle.getCargoClasePeriodo().getGeografica() == null ? null
                        : detalle.getCargoClasePeriodo().getGeografica().getNombre(),
                detalle.getCargoClasePeriodo() == null ? 0
                        : detalle.getCargoClasePeriodo().getHoras(),
                detalle.getValorHora());
    }

    private <T> Map<Long, List<T>> group(List<T> valores, Function<T, Long> key) {
        if (valores == null) return Map.of();
        return valores.stream()
                .filter(Objects::nonNull)
                .filter(valor -> key.apply(valor) != null)
                .collect(Collectors.groupingBy(key));
    }

    private static byte valor(Byte valor) {
        return valor == null ? 0 : valor;
    }
}
