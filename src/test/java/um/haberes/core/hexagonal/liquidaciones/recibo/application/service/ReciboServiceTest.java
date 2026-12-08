package um.haberes.core.hexagonal.liquidaciones.recibo.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.ObjectMapper;

import um.haberes.core.hexagonal.configuracion.empresa.application.service.EmpresaService;
import um.haberes.core.hexagonal.configuracion.empresa.domain.model.Empresa;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.application.service.CargoLiquidacionService;
import um.haberes.core.hexagonal.liquidaciones.cargo_liquidacion.domain.model.CargoLiquidacion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.application.service.ContribucionCalculoService;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ContribucionLegajo;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.ContribucionLinea;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.RubroContribucion;
import um.haberes.core.hexagonal.liquidaciones.contribucion.domain.model.TipoContribucion;
import um.haberes.core.hexagonal.liquidaciones.item.application.service.ItemService;
import um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.application.service.ItemDetalleService;
import um.haberes.core.hexagonal.liquidaciones.item_detalle.domain.model.ItemDetalle;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.application.service.LiquidacionService;
import um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.model.Recibo;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ReciboEventoRepository;
import um.haberes.core.hexagonal.liquidaciones.recibo.domain.ports.out.ReciboRepository;
import um.haberes.core.hexagonal.personas.persona.domain.model.Persona;
import um.haberes.core.model.CodigoGrupoEntity;
import um.haberes.core.model.ControlEntity;
import um.haberes.core.service.CodigoGrupoService;
import um.haberes.core.service.ControlService;

@ExtendWith(MockitoExtension.class)
class ReciboServiceTest {

    @Mock private ReciboRepository reciboRepository;
    @Mock private ReciboEventoRepository eventoRepository;
    @Mock private EmpresaService empresaService;
    @Mock private LiquidacionService liquidacionService;
    @Mock private ControlService controlService;
    @Mock private ItemService itemService;
    @Mock private ItemDetalleService itemDetalleService;
    @Mock private CodigoGrupoService codigoGrupoService;
    @Mock private ContribucionCalculoService contribucionCalculoService;
    @Mock private CargoLiquidacionService cargoLiquidacionService;

    @InjectMocks private ReciboService service;

    private final Item basico = item(1, "Básico", "1000");
    private final Item jubilacion = item(61, "Jubilación", "110");
    private final Item total = item(96, "Total remunerativo", "1000");

    private Item item(int codigo, String nombre, String importe) {
        return Item.builder().legajoId(1L).anho(2026).mes(11).codigoId(codigo)
                .codigoNombre(nombre).importe(new BigDecimal(importe)).build();
    }

    private CodigoGrupoEntity grupo(int codigo, int remunerativo, int deduccion) {
        CodigoGrupoEntity grupo = new CodigoGrupoEntity();
        grupo.setCodigoId(codigo);
        grupo.setRemunerativo((byte) remunerativo);
        grupo.setNoRemunerativo((byte) 0);
        grupo.setDeduccion((byte) deduccion);
        grupo.setTotal((byte) 0);
        return grupo;
    }

    @BeforeEach
    void setUp() {
        when(empresaService.findActual()).thenReturn(Optional.of(Empresa.builder()
                .empresaId(1L).razonSocial("Universidad de Mendoza").cuit("30518594466")
                .domicilio("Boulogne Sur Mer 683").localidad("Mendoza").build()));
        when(liquidacionService.getLiquidacionesByPeriodoLegajo(2026, 11, 1L, 0))
                .thenReturn(List.of(Liquidacion.builder().legajoId(1L).anho(2026).mes(11)
                        .persona(Persona.builder().cuil("20123456789").documento(new BigDecimal("12345678"))
                                .apellido("Pérez").nombre("Ana")
                                .altaAdministrativa(OffsetDateTime.of(2020, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC))
                                .build()).build()));
        ControlEntity control = new ControlEntity();
        control.setFechaDesde(OffsetDateTime.of(2026, 11, 1, 0, 0, 0, 0, ZoneOffset.UTC));
        control.setFechaHasta(OffsetDateTime.of(2026, 11, 30, 0, 0, 0, 0, ZoneOffset.UTC));
        control.setFechaPago(OffsetDateTime.of(2026, 11, 30, 0, 0, 0, 0, ZoneOffset.UTC));
        control.setFechaDeposito(OffsetDateTime.of(2026, 11, 12, 0, 0, 0, 0, ZoneOffset.UTC));
        when(controlService.findByPeriodo(2026, 11)).thenReturn(control);
        when(itemService.getItemsByLegajo(1L, 2026, 11)).thenReturn(List.of(basico, jubilacion, total));
        when(itemDetalleService.findAll(1L, 2026, 11)).thenReturn(List.of(
                ItemDetalle.builder().legajoId(1L).anho(2026).mes(11).codigoId(1)
                        .cantidad(BigDecimal.ONE).unidad("CARGO").baseCalculo(new BigDecimal("1000"))
                        .origen("CARGO").build(),
                ItemDetalle.builder().legajoId(1L).anho(2026).mes(11).codigoId(61)
                        .cantidad(BigDecimal.ONE).unidad("%").baseCalculo(new BigDecimal("1000"))
                        .porcentaje(new BigDecimal("11")).origen("APORTE").build()));
        when(codigoGrupoService.findAll()).thenReturn(List.of(grupo(1, 1, 0), grupo(61, 0, 1)));
        when(contribucionCalculoService.calcular(2026, 11, List.of(1L))).thenReturn(List.of(
                new ContribucionLegajo(1L, "20123456789", "Pérez, Ana",
                        new BigDecimal("1000"), new BigDecimal("1000"), new BigDecimal("1000"),
                        new BigDecimal("1000"), List.of(new ContribucionLinea("JUBPAT",
                                "Jubilación patronal", RubroContribucion.SEGURIDAD_SOCIAL,
                                TipoContribucion.LEGAL, new BigDecimal("1000"),
                                new BigDecimal("5.58"), BigDecimal.ZERO, new BigDecimal("55.80"))),
                        new BigDecimal("55.80"))));
        when(cargoLiquidacionService.findAllByLegajo(1L, 2026, 11)).thenReturn(List.of(
                CargoLiquidacion.builder().categoriaNombre("Profesor Titular").build()));
        when(reciboRepository.countByPeriodoAndTipo(2026, 11, "MENSUAL")).thenReturn(0L);
        when(reciboRepository.save(any(Recibo.class))).thenAnswer(invocation -> {
            Recibo recibo = invocation.getArgument(0);
            recibo.setReciboId(10L);
            return recibo;
        });
        when(eventoRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void emiteUnReciboConSnapshotNumeracionYHash() {
        Recibo recibo = service.emitir(1L, 2026, 11, "MENSUAL");

        assertThat(recibo.getReciboId()).isEqualTo(10L);
        assertThat(recibo.getNumero()).isEqualTo("R-202611-MENSUAL-00001");
        assertThat(recibo.getHashContenido()).hasSize(64);
        assertThat(recibo.getCodigoVerificacion()).hasSize(16);
        assertThat(recibo.getTotalRemunerativo()).isEqualByComparingTo("1000.00");
        assertThat(recibo.getTotalDeduccion()).isEqualByComparingTo("110.00");
        assertThat(recibo.getTotalNeto()).isEqualByComparingTo("890.00");
        assertThat(recibo.getTotalContribuciones()).isEqualByComparingTo("55.80");
        assertThat(recibo.getContenidoJson()).contains("REMUNERATIVO", "DEDUCCION", "CONTRIBUCION",
                "Profesor Titular");
    }
}
