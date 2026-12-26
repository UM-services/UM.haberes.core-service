package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.imputacion.ImputacionIndividualResponse;
import um.haberes.core.hexagonal.contabilidad.cargo_clase_imputacion.domain.ports.in.CreateCargoClaseImputacionUseCase;
import um.haberes.core.hexagonal.contabilidad.cargo_clase_imputacion.domain.ports.in.GetAllCargoClaseImputacionesUseCase;
import um.haberes.core.hexagonal.contabilidad.cargo_clase_imputacion.domain.ports.in.UpdateCargoClaseImputacionUseCase;
import um.haberes.core.hexagonal.contabilidad.categoria_imputacion.domain.ports.in.CreateCategoriaImputacionUseCase;
import um.haberes.core.hexagonal.contabilidad.categoria_imputacion.domain.ports.in.GetAllCategoriaImputacionesUseCase;
import um.haberes.core.hexagonal.contabilidad.categoria_imputacion.domain.ports.in.UpdateCategoriaImputacionUseCase;
import um.haberes.core.hexagonal.contabilidad.codigo_imputacion.domain.ports.in.CreateCodigoImputacionUseCase;
import um.haberes.core.hexagonal.contabilidad.codigo_imputacion.domain.ports.in.GetAllCodigoImputacionesUseCase;
import um.haberes.core.hexagonal.contabilidad.codigo_imputacion.domain.ports.in.UpdateCodigoImputacionUseCase;
import um.haberes.core.hexagonal.contabilidad.externos.domain.ports.in.GetCuentaMovimientosExternosUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_cargo_clase_imputacion.domain.ports.in.CreateLegajoCargoClaseImputacionUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_cargo_clase_imputacion.domain.ports.in.DeleteLegajoCargoClaseImputacionesByLegajoUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_cargo_clase_imputacion.domain.ports.in.DeleteLegajoCargoClaseImputacionesByPeriodoUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_cargo_clase_imputacion.domain.ports.in.FindLegajoCargoClaseImputacionesByLegajoUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_categoria_imputacion.domain.ports.in.CreateLegajoCategoriaImputacionUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_categoria_imputacion.domain.ports.in.DeleteLegajoCategoriaImputacionesByLegajoUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_categoria_imputacion.domain.ports.in.DeleteLegajoCategoriaImputacionesByPeriodoUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_categoria_imputacion.domain.ports.in.FindLegajoCategoriaImputacionesByLegajoUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.ports.in.CreateLegajoCodigoImputacionUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.ports.in.DeleteLegajoCodigoImputacionesByLegajoUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.ports.in.DeleteLegajoCodigoImputacionesByPeriodoUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.ports.in.FindLegajoCodigoImputacionesByLegajoUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_contabilidad.domain.ports.in.CreateLegajoContabilidadUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_contabilidad.domain.ports.in.GetLegajoContabilidadByUniqueUseCase;
import um.haberes.core.hexagonal.facultad.domain.ports.in.GetAllFacultadesUseCase;
import um.haberes.core.hexagonal.geografica.domain.ports.in.GetAllGeograficasUseCase;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in.GetActividadByUniqueUseCase;
import um.haberes.core.hexagonal.liquidaciones.actividad.domain.ports.in.UpdateActividadUseCase;
import um.haberes.core.hexagonal.liquidaciones.adicional.domain.ports.in.GetLiquidacionAdicionalUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in.CargoClaseDetalleUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in.CargoClaseUseCase;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.ports.in.GetCargoLiquidacionesByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.ports.in.GetAllCategoriasUseCase;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.ports.in.GetAllCodigosUseCase;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.ports.in.GetCodigoGrupoUseCase;
import um.haberes.core.hexagonal.liquidaciones.designacion.domain.ports.in.DesignacionToolUseCase;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemByUniqueKeyUseCase;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemsByLegajoAndCodigosUseCase;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.ports.in.GetLiquidacionByUniqueKeyUseCase;
import um.haberes.core.hexagonal.personas.dependencia.domain.ports.in.GetAllDependenciasUseCase;
import um.haberes.core.hexagonal.contabilidad.legajo_cargo_clase_imputacion.domain.model.LegajoCargoClaseImputacion;
import um.haberes.core.hexagonal.contabilidad.legajo_categoria_imputacion.domain.model.LegajoCategoriaImputacion;
import um.haberes.core.hexagonal.contabilidad.legajo_codigo_imputacion.domain.model.LegajoCodigoImputacion;
import um.haberes.core.hexagonal.contabilidad.legajo_contabilidad.domain.model.LegajoContabilidad;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClase;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetalle;
import um.haberes.core.hexagonal.liquidaciones.categoria.domain.model.Categoria;
import um.haberes.core.hexagonal.liquidaciones.codigo.domain.model.Codigo;
import um.haberes.core.hexagonal.liquidaciones.codigo_grupo.domain.model.CodigoGrupo;
import um.haberes.core.hexagonal.personas.dependencia.domain.model.Dependencia;
import um.haberes.core.hexagonal.facultad.domain.model.Facultad;
import um.haberes.core.hexagonal.geografica.domain.model.Geografica;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContableServiceImputacionTest {

    @Mock private FindLegajoCargoClaseImputacionesByLegajoUseCase findLegajoCargoClaseImputacionesByLegajoUseCase;
    @Mock private CreateLegajoCargoClaseImputacionUseCase createLegajoCargoClaseImputacionUseCase;
    @Mock private DeleteLegajoCargoClaseImputacionesByLegajoUseCase deleteLegajoCargoClaseImputacionesByLegajoUseCase;
    @Mock private DeleteLegajoCargoClaseImputacionesByPeriodoUseCase deleteLegajoCargoClaseImputacionesByPeriodoUseCase;
    @Mock private FindLegajoCategoriaImputacionesByLegajoUseCase findLegajoCategoriaImputacionesByLegajoUseCase;
    @Mock private CreateLegajoCategoriaImputacionUseCase createLegajoCategoriaImputacionUseCase;
    @Mock private DeleteLegajoCategoriaImputacionesByLegajoUseCase deleteLegajoCategoriaImputacionesByLegajoUseCase;
    @Mock private DeleteLegajoCategoriaImputacionesByPeriodoUseCase deleteLegajoCategoriaImputacionesByPeriodoUseCase;
    @Mock private FindLegajoCodigoImputacionesByLegajoUseCase findLegajoCodigoImputacionesByLegajoUseCase;
    @Mock private CreateLegajoCodigoImputacionUseCase createLegajoCodigoImputacionUseCase;
    @Mock private DeleteLegajoCodigoImputacionesByLegajoUseCase deleteLegajoCodigoImputacionesByLegajoUseCase;
    @Mock private DeleteLegajoCodigoImputacionesByPeriodoUseCase deleteLegajoCodigoImputacionesByPeriodoUseCase;
    @Mock private GetItemByUniqueKeyUseCase getItemByUniqueKeyUseCase;
    @Mock private GetItemsByLegajoAndCodigosUseCase getItemsByLegajoAndCodigosUseCase;
    @Mock private DesignacionToolUseCase designacionToolUseCase;
    @Mock private GetLiquidacionByUniqueKeyUseCase getLiquidacionByUniqueKeyUseCase;
    @Mock private GetCargoLiquidacionesByLegajoUseCase getCargoLiquidacionesByLegajoUseCase;
    @Mock private GetAllCategoriaImputacionesUseCase getAllCategoriaImputacionesUseCase;
    @Mock private CreateCategoriaImputacionUseCase createCategoriaImputacionUseCase;
    @Mock private UpdateCategoriaImputacionUseCase updateCategoriaImputacionUseCase;
    @Mock private CargoClaseDetalleUseCase cargoClaseDetalleUseCase;
    @Mock private GetAllCargoClaseImputacionesUseCase getAllCargoClaseImputacionesUseCase;
    @Mock private CreateCargoClaseImputacionUseCase createCargoClaseImputacionUseCase;
    @Mock private UpdateCargoClaseImputacionUseCase updateCargoClaseImputacionUseCase;
    @Mock private GetActividadByUniqueUseCase getActividadByUniqueUseCase;
    @Mock private UpdateActividadUseCase updateActividadUseCase;
    @Mock private GetAllCodigosUseCase getAllCodigosUseCase;
    @Mock private GetAllCodigoImputacionesUseCase getAllCodigoImputacionesUseCase;
    @Mock private CreateCodigoImputacionUseCase createCodigoImputacionUseCase;
    @Mock private UpdateCodigoImputacionUseCase updateCodigoImputacionUseCase;
    @Mock private GetLegajoContabilidadByUniqueUseCase getLegajoContabilidadByUniqueUseCase;
    @Mock private CreateLegajoContabilidadUseCase createLegajoContabilidadUseCase;
    @Mock private GetCodigoGrupoUseCase getCodigoGrupoUseCase;
    @Mock private GetLiquidacionAdicionalUseCase getLiquidacionAdicionalUseCase;
    @Mock private GetCuentaMovimientosExternosUseCase getCuentaMovimientosExternosUseCase;
    @Mock private GetAllCategoriasUseCase getAllCategoriasUseCase;
    @Mock private CargoClaseUseCase cargoClaseUseCase;
    @Mock private GetAllFacultadesUseCase getAllFacultadesUseCase;
    @Mock private GetAllGeograficasUseCase getAllGeograficasUseCase;
    @Mock private GetAllDependenciasUseCase getAllDependenciasUseCase;

    private ContableService contableService;

    @BeforeEach
    void setUp() {
        contableService = new ContableService(
                findLegajoCargoClaseImputacionesByLegajoUseCase,
                createLegajoCargoClaseImputacionUseCase,
                deleteLegajoCargoClaseImputacionesByLegajoUseCase,
                deleteLegajoCargoClaseImputacionesByPeriodoUseCase,
                findLegajoCategoriaImputacionesByLegajoUseCase,
                createLegajoCategoriaImputacionUseCase,
                deleteLegajoCategoriaImputacionesByLegajoUseCase,
                deleteLegajoCategoriaImputacionesByPeriodoUseCase,
                findLegajoCodigoImputacionesByLegajoUseCase,
                createLegajoCodigoImputacionUseCase,
                deleteLegajoCodigoImputacionesByLegajoUseCase,
                deleteLegajoCodigoImputacionesByPeriodoUseCase,
                getItemByUniqueKeyUseCase,
                getItemsByLegajoAndCodigosUseCase,
                designacionToolUseCase,
                getLiquidacionByUniqueKeyUseCase,
                getCargoLiquidacionesByLegajoUseCase,
                getAllCategoriaImputacionesUseCase,
                createCategoriaImputacionUseCase,
                updateCategoriaImputacionUseCase,
                cargoClaseDetalleUseCase,
                getAllCargoClaseImputacionesUseCase,
                createCargoClaseImputacionUseCase,
                updateCargoClaseImputacionUseCase,
                getActividadByUniqueUseCase,
                updateActividadUseCase,
                getAllCodigosUseCase,
                getAllCodigoImputacionesUseCase,
                createCodigoImputacionUseCase,
                updateCodigoImputacionUseCase,
                getLegajoContabilidadByUniqueUseCase,
                createLegajoContabilidadUseCase,
                getCodigoGrupoUseCase,
                getLiquidacionAdicionalUseCase,
                getCuentaMovimientosExternosUseCase,
                getAllCategoriasUseCase,
                cargoClaseUseCase,
                getAllFacultadesUseCase,
                getAllGeograficasUseCase,
                getAllDependenciasUseCase
        );
    }

    @Test
    void getImputacionIndividual_calculatesTotalsAndResolvesCatalogsCorrectly() {
        Long legajoId = 1234L;
        Integer anho = 2026;
        Integer mes = 3;

        // Imputaciones
        LegajoCategoriaImputacion catImp = new LegajoCategoriaImputacion(
                1L, legajoId, anho, mes, 10, 1, 2, 100,
                new BigDecimal("210101"), new BigDecimal("50000.00"), new BigDecimal("10000.00"), BigDecimal.ZERO);
        when(findLegajoCategoriaImputacionesByLegajoUseCase.findLegajoCategoriaImputacionesByLegajo(legajoId, anho, mes)).thenReturn(List.of(catImp));

        LegajoCargoClaseImputacion claseImp = new LegajoCargoClaseImputacion(
                2L, legajoId, anho, mes, 10, 1, 2, 200L,
                new BigDecimal("210102"), new BigDecimal("30000.00"), new BigDecimal("5000.00"), BigDecimal.ZERO);
        when(findLegajoCargoClaseImputacionesByLegajoUseCase.findLegajoCargoClaseImputacionesByLegajo(legajoId, anho, mes)).thenReturn(List.of(claseImp));

        LegajoCodigoImputacion codImpRemun = new LegajoCodigoImputacion(
                3L, legajoId, anho, mes, 10, 1, 2, 10,
                new BigDecimal("210103"), new BigDecimal("15000.00"), BigDecimal.ZERO);
        LegajoCodigoImputacion codImpNoRemun = new LegajoCodigoImputacion(
                4L, legajoId, anho, mes, 10, 1, 2, 50,
                new BigDecimal("210104"), new BigDecimal("7000.00"), BigDecimal.ZERO);
        when(findLegajoCodigoImputacionesByLegajoUseCase.findLegajoCodigoImputacionesByLegajo(legajoId, anho, mes))
                .thenReturn(List.of(codImpRemun, codImpNoRemun));

        // Catálogos
        Categoria cat = Categoria.builder().categoriaId(100).nombre("Administrativo Principal").build();
        when(getAllCategoriasUseCase.getAllCategorias()).thenReturn(List.of(cat));

        CargoClase cargoClase = CargoClase.builder().cargoClaseId(200L).nombre("Profesor Titular").build();
        when(cargoClaseUseCase.findAll()).thenReturn(List.of(cargoClase));

        Codigo cod10 = Codigo.builder().codigoId(10).nombre("Básico Extra").build();
        Codigo cod50 = Codigo.builder().codigoId(50).nombre("Refrigerio").build();
        when(getAllCodigosUseCase.getAllCodigos()).thenReturn(List.of(cod10, cod50));

        Facultad fac = Facultad.builder().facultadId(1).nombre("Facultad de Ingeniería").build();
        when(getAllFacultadesUseCase.getAll()).thenReturn(List.of(fac));

        Geografica geo = Geografica.builder().geograficaId(2).nombre("Sede Central").build();
        when(getAllGeograficasUseCase.getAllGeograficas()).thenReturn(List.of(geo));

        Dependencia dep = Dependencia.builder().dependenciaId(10).acronimo("FI-CENTRAL").nombre("Facultad Ing").build();
        when(getAllDependenciasUseCase.getAllDependencias()).thenReturn(List.of(dep));

        // Grupos remunerativos (código 10 es remunerativo, 50 no lo es)
        CodigoGrupo grupoRemun = new CodigoGrupo();
        grupoRemun.setCodigoId(10);
        grupoRemun.setRemunerativo((byte) 1);
        when(getCodigoGrupoUseCase.findAllByRemunerativo((byte) 1)).thenReturn(List.of(grupoRemun));

        // Control contable
        LegajoContabilidad contabilidad = LegajoContabilidad.builder()
                .legajoId(legajoId)
                .anho(anho)
                .mes(mes)
                .diferencia((byte) 1)
                .build();
        when(getLegajoContabilidadByUniqueUseCase.getLegajoContabilidadByUnique(legajoId, anho, mes)).thenReturn(Optional.of(contabilidad));

        // Ejecutar
        ImputacionIndividualResponse response = contableService.getImputacionIndividual(legajoId, anho, mes);

        // Aserciones generales
        assertNotNull(response);
        assertEquals(legajoId, response.getLegajoId());
        assertEquals(anho, response.getAnho());
        assertEquals(mes, response.getMes());
        assertEquals((byte) 1, response.getDiferencia());

        // Aserciones de cargos (categorías)
        assertEquals(1, response.getCargos().size());
        assertEquals("Administrativo Principal", response.getCargos().get(0).getCategoriaNombre());
        assertEquals("FI-CENTRAL", response.getCargos().get(0).getDependenciaAcronimo());
        assertEquals("Facultad de Ingeniería", response.getCargos().get(0).getFacultadNombre());
        assertEquals("Sede Central", response.getCargos().get(0).getGeograficaNombre());
        assertEquals(new BigDecimal("50000.00"), response.getCargos().get(0).getBasico());
        assertEquals(new BigDecimal("10000.00"), response.getCargos().get(0).getAntiguedad());

        // Aserciones de cargos con clase
        assertEquals(1, response.getCargosClase().size());
        assertEquals("Profesor Titular", response.getCargosClase().get(0).getCargoClaseNombre());
        assertEquals(new BigDecimal("30000.00"), response.getCargosClase().get(0).getBasico());
        assertEquals(new BigDecimal("5000.00"), response.getCargosClase().get(0).getAntiguedad());

        // Aserciones de códigos
        assertEquals(2, response.getCodigos().size());
        assertTrue(response.getCodigos().get(0).getRemunerativo());
        assertFalse(response.getCodigos().get(1).getRemunerativo());

        // Aserciones de totales:
        // Total cargos: 50.000 + 10.000 = 60.000
        // Total clases: 30.000 + 5.000 = 35.000
        // Remunerativo códigos: 15.000
        // Total Bruto: 60.000 + 35.000 + 15.000 = 110.000
        // No remunerativo: 7.000
        assertEquals(new BigDecimal("60000.00"), response.getTotales().getTotalCargosBasico().add(response.getTotales().getTotalCargosAntiguedad()));
        assertEquals(new BigDecimal("35000.00"), response.getTotales().getTotalClasesBasico().add(response.getTotales().getTotalClasesAntiguedad()));
        assertEquals(new BigDecimal("22000.00"), response.getTotales().getTotalCodigosImporte());
        assertEquals(new BigDecimal("110000.00"), response.getTotales().getTotalBruto());
        assertEquals(new BigDecimal("7000.00"), response.getTotales().getTotalNoRemunerativo());
    }

    @Test
    void getImputacionIndividual_handlesMissingLegajoContabilidadGracefully() {
        Long legajoId = 9999L;
        Integer anho = 2026;
        Integer mes = 3;

        when(findLegajoCategoriaImputacionesByLegajoUseCase.findLegajoCategoriaImputacionesByLegajo(legajoId, anho, mes)).thenReturn(List.of());
        when(findLegajoCargoClaseImputacionesByLegajoUseCase.findLegajoCargoClaseImputacionesByLegajo(legajoId, anho, mes)).thenReturn(List.of());
        when(findLegajoCodigoImputacionesByLegajoUseCase.findLegajoCodigoImputacionesByLegajo(legajoId, anho, mes)).thenReturn(List.of());
        when(getAllCategoriasUseCase.getAllCategorias()).thenReturn(List.of());
        when(cargoClaseUseCase.findAll()).thenReturn(List.of());
        when(getAllCodigosUseCase.getAllCodigos()).thenReturn(List.of());
        when(getAllFacultadesUseCase.getAll()).thenReturn(List.of());
        when(getAllGeograficasUseCase.getAllGeograficas()).thenReturn(List.of());
        when(getAllDependenciasUseCase.getAllDependencias()).thenReturn(List.of());
        when(getCodigoGrupoUseCase.findAllByRemunerativo((byte) 1)).thenReturn(List.of());
        when(getLegajoContabilidadByUniqueUseCase.getLegajoContabilidadByUnique(legajoId, anho, mes)).thenReturn(Optional.empty());

        ImputacionIndividualResponse response = contableService.getImputacionIndividual(legajoId, anho, mes);

        assertNotNull(response);
        assertEquals((byte) 0, response.getDiferencia());
        assertEquals(BigDecimal.ZERO, response.getTotales().getTotalBruto());
        assertEquals(BigDecimal.ZERO, response.getTotales().getTotalNoRemunerativo());
    }
}
