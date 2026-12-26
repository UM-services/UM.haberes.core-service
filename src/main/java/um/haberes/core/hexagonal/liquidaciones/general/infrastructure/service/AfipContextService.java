package um.haberes.core.hexagonal.liquidaciones.general.infrastructure.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.ports.in.CargoClaseDetalleUseCase;
import um.haberes.core.hexagonal.liquidaciones.general.infrastructure.service.MakeLiquidacionService;
import um.haberes.core.hexagonal.liquidaciones.general.domain.model.AfipContext;
import um.haberes.core.hexagonal.liquidaciones.general.domain.model.LiquidacionState;
import um.haberes.core.hexagonal.liquidaciones.general.domain.ports.in.MakeAfipContextUseCase;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemsByLegajoUseCase;
import um.haberes.core.hexagonal.liquidaciones.item.domain.ports.in.GetItemsByLegajoIdsAndPeriodoUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GetNovedadesByCodigoUseCase;
import um.haberes.core.hexagonal.liquidaciones.novedad.domain.ports.in.GetNovedadByUniqueKeyWithoutDependenciaUseCase;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AfipContextService implements MakeAfipContextUseCase {

    private final GetItemsByLegajoUseCase getItemsByLegajoUseCase;
    private final GetItemsByLegajoIdsAndPeriodoUseCase getItemsByLegajoIdsAndPeriodoUseCase;
    private final GetNovedadByUniqueKeyWithoutDependenciaUseCase getNovedadByUniqueKeyWithoutDependenciaUseCase;
    private final GetNovedadesByCodigoUseCase getNovedadesByCodigoUseCase;
    private final MakeLiquidacionService makeLiquidacionService;
    private final CargoClaseDetalleUseCase cargoClaseDetalleService;

    @Override
    public AfipContext makeByLegajo(um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion liquidacion, um.haberes.core.hexagonal.liquidaciones.control.domain.model.Control control) {
        Long legajoId = Objects.requireNonNull(liquidacion.getPersona()).getLegajoId();
        Integer anho = liquidacion.getAnho();
        Integer mes = liquidacion.getMes();
        Map<Integer, um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item> items =
                getItemsByLegajoUseCase.getItemsByLegajo(legajoId, anho, mes).stream()
                        .collect(Collectors.toMap(
                                um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item::getCodigoId,
                                item -> item));
        List<um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetalle> cargoClases =
                cargoClaseDetalleService.findAllByLegajo(legajoId, anho, mes);
        int diasNoTrabajados = getNovedadByUniqueKeyWithoutDependenciaUseCase
                .getNovedadByUniqueKeyWithoutDependencia(legajoId, anho, mes, 18)
                .map(novedad -> novedad.getImporte().intValue()).orElse(0);
        return make(liquidacion, control, items, cargoClases, diasNoTrabajados);
    }

    @Override
    public Map<Long, AfipContext> makeByLegajos(
            List<um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion> liquidaciones,
            um.haberes.core.hexagonal.liquidaciones.control.domain.model.Control control) {
        if (liquidaciones == null || liquidaciones.isEmpty()) {
            return Map.of();
        }
        Map<Long, AfipContext> resultado = new HashMap<>();
        Map<String, List<um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion>> porPeriodo =
                liquidaciones.stream().collect(Collectors.groupingBy(l -> l.getAnho() + "." + l.getMes()));
        for (var entrada : porPeriodo.entrySet()) {
            List<um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion> grupo =
                    entrada.getValue();
            var primera = grupo.getFirst();
            Integer anho = primera.getAnho();
            Integer mes = primera.getMes();
            List<Long> legajoIds = grupo.stream()
                    .map(l -> Objects.requireNonNull(l.getPersona()).getLegajoId())
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();
            Map<Long, Map<Integer, um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item>> itemsPorLegajo =
                    new HashMap<>();
            if (!legajoIds.isEmpty()) {
                for (um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item item
                        : getItemsByLegajoIdsAndPeriodoUseCase.getItemsByLegajoIdsAndPeriodo(legajoIds, anho, mes)) {
                    if (item.getLegajoId() != null) {
                        itemsPorLegajo.computeIfAbsent(item.getLegajoId(), k -> new HashMap<>())
                                .put(item.getCodigoId(), item);
                    }
                }
            }
            Map<Long, List<um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetalle>> cargosPorLegajo =
                    new HashMap<>();
            if (!legajoIds.isEmpty()) {
                for (um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetalle detalle
                        : cargoClaseDetalleService.findAllByLegajoIdsAndPeriodo(legajoIds, anho, mes)) {
                    if (detalle.getLegajoId() != null) {
                        cargosPorLegajo.computeIfAbsent(detalle.getLegajoId(), k -> new ArrayList<>()).add(detalle);
                    }
                }
            }
            Map<Long, Integer> diasPorLegajo = new HashMap<>();
            for (um.haberes.core.hexagonal.liquidaciones.novedad.domain.model.Novedad novedad
                    : getNovedadesByCodigoUseCase.getNovedadesByCodigo(18, anho, mes)) {
                if (novedad.getDependenciaId() == null && novedad.getLegajoId() != null) {
                    diasPorLegajo.putIfAbsent(novedad.getLegajoId(), novedad.getImporte().intValue());
                }
            }
            for (um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion liquidacion : grupo) {
                Long legajoId = Objects.requireNonNull(liquidacion.getPersona()).getLegajoId();
                resultado.put(legajoId, make(liquidacion, control,
                        itemsPorLegajo.getOrDefault(legajoId, Map.of()),
                        cargosPorLegajo.getOrDefault(legajoId, List.of()),
                        diasPorLegajo.getOrDefault(legajoId, 0)));
            }
        }
        return resultado;
    }

    private AfipContext make(um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.Liquidacion liquidacion,
            um.haberes.core.hexagonal.liquidaciones.control.domain.model.Control control,
            Map<Integer, um.haberes.core.hexagonal.liquidaciones.item.domain.model.Item> items,
            List<um.haberes.core.hexagonal.liquidaciones.cargo_clase.domain.model.CargoClaseDetalle> cargoClases,
            int diasNoTrabajados) {

        int afipZona = 0;
        int afipHijos = 0;
        int afipEsposa = 0;
        int afipRegimen = 0;
        int afipActividad = 0;
        int afipCondicion = 0;
        int afipSituacion = 0;
        int afipAdherentes = 0;
        int afipSiniestrado = 0;
        int afipTipoEmpleado = 0;
        int afipDiasTrabajados = 0;
        int afipModeloContratacion = 0;
        int afipReduccion = 0;
        int afipTipoEmpresa = 0;
        long afipObraSocial = 0;
        BigDecimal afipCapitalLRT = BigDecimal.ZERO;
        BigDecimal remuneracionImponible1 = BigDecimal.ZERO;
        BigDecimal remuneracionImponible2 = BigDecimal.ZERO;
        BigDecimal remuneracionImponible3 = BigDecimal.ZERO;
        BigDecimal remuneracionImponible4 = BigDecimal.ZERO;
        BigDecimal remuneracionImponible5 = BigDecimal.ZERO;
        BigDecimal minimoObraSocial = BigDecimal.ZERO;
        BigDecimal porcentajeObraSocialEmpleado = BigDecimal.ZERO;
        BigDecimal porcentajeObraSocialPatronal = BigDecimal.ZERO;
        BigDecimal coeficiente = BigDecimal.ZERO;
        BigDecimal importeBruto = BigDecimal.ZERO;
        BigDecimal importeRemunerativo = BigDecimal.ZERO;
        BigDecimal importeNoRemunerativo = BigDecimal.ZERO;
        BigDecimal incrementoSalarial = BigDecimal.ZERO;
        BigDecimal afipSAC = BigDecimal.ZERO;
        BigDecimal afipExcedenteOS = BigDecimal.ZERO;
        BigDecimal afipExcedenteSS = BigDecimal.ZERO;
        BigDecimal afipRemunerativo01 = BigDecimal.ZERO;
        BigDecimal afipRemunerativo02 = BigDecimal.ZERO;
        BigDecimal afipRemunerativo03 = BigDecimal.ZERO;
        BigDecimal afipRemunerativo04 = BigDecimal.ZERO;
        BigDecimal afipRemunerativo05 = BigDecimal.ZERO;
        BigDecimal afipRemunerativo08 = BigDecimal.ZERO;
        BigDecimal afipRemunerativo10 = BigDecimal.ZERO;
        BigDecimal afipRemunerativo11 = BigDecimal.ZERO;
        BigDecimal afipNoRemunerativo = BigDecimal.ZERO;
        BigDecimal afipImporteDetraer = BigDecimal.ZERO;
        BigDecimal afipSueldoAdicional = BigDecimal.ZERO;
        BigDecimal afipSalarioFamiliar = BigDecimal.ZERO;
        BigDecimal afipAporteVoluntario = BigDecimal.ZERO;
        BigDecimal afipAporteAdicionalSS = BigDecimal.ZERO;
        BigDecimal afipAporteAdicionalOS = BigDecimal.ZERO;
        BigDecimal afipRemuneracionTotal = BigDecimal.ZERO;
        BigDecimal afipBaseCalculoDiferencialAportesOSyFSR = BigDecimal.ZERO;
        BigDecimal afipBaseCalculoDiferencialOSyFSR = BigDecimal.ZERO;

        String afipLocalidad = "";

        remuneracionImponible1 = control.getMaximo1sijp();
        remuneracionImponible2 = control.getMaximo2sijp();
        remuneracionImponible3 = control.getMaximo3sijp();
        remuneracionImponible4 = control.getMaximo4sijp();
        remuneracionImponible5 = control.getMaximo5sijp();
        minimoObraSocial = control.getMinimoAporte();
        porcentajeObraSocialEmpleado = control.getOsociaem();
        porcentajeObraSocialPatronal = control.getOsocipat();
        int mesLiquidacion = Objects.requireNonNull(control.getFechaHasta()).getMonthValue();

        coeficiente = BigDecimal.ONE;
        if (mesLiquidacion == 6 || mesLiquidacion == 12) {
            coeficiente = new BigDecimal("1.5");
        }

        Long legajoId = Objects.requireNonNull(liquidacion.getPersona()).getLegajoId();
        Integer anho = liquidacion.getAnho();
        Integer mes = liquidacion.getMes();

        LiquidacionState state = LiquidacionState.builder()
                .persona(toPersona(liquidacion.getPersona()))
                .control(control)
                .items(items)
                .cargoClases(cargoClases)
                .build();

        // Calcula Bruto
        if (items.containsKey(96)) {
            importeRemunerativo = items.get(96).getImporte();
        }
        // No remunerativos
        if (items.containsKey(97)) {
            importeNoRemunerativo = items.get(97).getImporte();
        }
        importeBruto = importeRemunerativo.add(importeNoRemunerativo);
        afipRemuneracionTotal = importeBruto;
        // Calcula SAC
        if (items.containsKey(3)) {
            afipSAC = items.get(3).getImporte();
        }
        afipSueldoAdicional = importeRemunerativo.subtract(afipSAC);
        // Calcula Salario Familiar
        Integer[] codigosSalarioFamiliar = {60, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44};
        for (Integer codigoIdSalarioFamiliar : codigosSalarioFamiliar) {
            if (items.containsKey(codigoIdSalarioFamiliar)) {
                afipSalarioFamiliar = afipSalarioFamiliar.add(items.get(codigoIdSalarioFamiliar).getImporte());
            }
        }
        // Calculo Incremento Salarial
        if (items.containsKey(51)) {
            incrementoSalarial = items.get(51).getImporte();
        }
        // Calculo Resto
        afipAporteVoluntario = BigDecimal.ZERO;
        afipNoRemunerativo = importeNoRemunerativo;
        afipRemunerativo11 = BigDecimal.ZERO;
        afipAporteAdicionalOS = BigDecimal.ZERO;
        afipExcedenteSS = BigDecimal.ZERO;
        afipExcedenteOS = BigDecimal.ZERO;

        afipRemunerativo01 = importeRemunerativo;
        if (afipRemuneracionTotal.compareTo(remuneracionImponible1.multiply(coeficiente)) > 0) {
            afipRemunerativo01 = remuneracionImponible1.multiply(coeficiente);
        }

        afipRemunerativo02 = importeRemunerativo;

        afipImporteDetraer = control.getMinimoAporte();
        BigDecimal mitad = control.getMinimoAporte().divide(new BigDecimal(2), 2, RoundingMode.HALF_UP);
        if (afipRemunerativo02.subtract(BigDecimal.valueOf(7003.68)).compareTo(mitad) > 0) {
            afipImporteDetraer = BigDecimal.valueOf(7003.68);
        } else {
            afipImporteDetraer = afipRemunerativo02.subtract(mitad);
        }
        if (afipImporteDetraer.compareTo(BigDecimal.ZERO) < 0) {
            afipImporteDetraer = BigDecimal.ZERO;
        }
        afipRemunerativo10 = afipRemunerativo02.subtract(afipImporteDetraer);
        if (afipImporteDetraer.compareTo(BigDecimal.ZERO) == 0) {
            afipRemunerativo10 = BigDecimal.ZERO;
        }

        afipRemunerativo03 = importeRemunerativo;
        afipRemunerativo04 = afipRemunerativo01;
        afipRemunerativo05 = importeRemunerativo;
        if (afipRemuneracionTotal.compareTo(remuneracionImponible5.multiply(coeficiente)) > 0) {
            afipRemunerativo05 = remuneracionImponible5.multiply(coeficiente);
        }
        afipRemunerativo08 = afipRemunerativo01;

        afipDiasTrabajados = 30 - diasNoTrabajados;
        afipEsposa = 0;
        afipHijos = 0;
        afipSituacion = liquidacion.getPersona().getSituacionAfip();
        if (liquidacion.getPersona().getEstado() == 9) {
            afipSituacion = 1;
        }
        afipCondicion = liquidacion.getPersona().getEstadoAfip();
        afipModeloContratacion = liquidacion.getPersona().getModeloContratacionAfip();
        afipActividad = liquidacion.getPersona().getActividadAfip();
        afipZona = liquidacion.getPersona().getLocalidadAfip();
        afipAporteAdicionalSS = BigDecimal.ZERO;
        afipRegimen = 1;
        afipObraSocial = 0;
        if (liquidacion.getPersona().getObraSocial() != null) {
            afipObraSocial = liquidacion.getPersona().getObraSocial();
        }
        if (afipObraSocial == 0) {
            afipAporteAdicionalOS = BigDecimal.ZERO;
        }
        afipAdherentes = 0;
        afipLocalidad = "Mendoza-Gran Mendoza";
        afipSiniestrado = 0;
        afipReduccion = 0;
        afipCapitalLRT = BigDecimal.ZERO;
        afipTipoEmpleado = 1;

        afipTipoEmpresa = 1;
        if (makeLiquidacionService.evaluateEtec(state)) {
            afipTipoEmpresa = 7;
        }

//        afipBaseCalculoDiferencialAportesOSyFSR = control.getMinimoAporte().subtract(afipRemunerativo04);
//        if (afipBaseCalculoDiferencialAportesOSyFSR.compareTo(BigDecimal.ZERO) < 0) {
//            afipBaseCalculoDiferencialAportesOSyFSR = BigDecimal.ZERO;
//        }
//        afipBaseCalculoDiferencialOSyFSR = afipBaseCalculoDiferencialAportesOSyFSR;

        AfipContext afipContext = new AfipContext();
        afipContext.setLegajoId(legajoId);
        afipContext.setCuil(liquidacion.getPersona().getCuil());
        afipContext.setConyuge(afipEsposa);
        afipContext.setCantidadHijos(afipHijos);
        afipContext.setMarcaCCT(1);
        afipContext.setMarcaSCVO(1);
        afipContext.setMarcaCorrespondeReduccion(afipReduccion);
        afipContext.setTipoEmpresa(afipTipoEmpresa);
        afipContext.setTipoOperacion(0);
        afipContext.setCodigoSituacion(afipSituacion);
        afipContext.setCodigoCondicion(afipCondicion);
        afipContext.setCodigoActividad(afipActividad);
        afipContext.setCodigoModalidadContratacion(afipModeloContratacion);
        afipContext.setCodigoSiniestrado(afipSiniestrado);
        afipContext.setCodigoLocalidad(afipZona);
        afipContext.setSituacionRevista1(afipSituacion);
        afipContext.setDiaInicioSituacionRevista1(1);
        afipContext.setSituacionRevista2(1);
        afipContext.setDiaInicioSituacionRevista2(0);
        afipContext.setSituacionRevista3(1);
        afipContext.setDiaInicioSituacionRevista3(0);
        afipContext.setCantidadDiasTrabajados(afipDiasTrabajados);
        afipContext.setHorasTrabajadas(0);
        afipContext.setPorcentajeAporteAdicionalSS(BigDecimal.ZERO);
        afipContext.setContribucionTareaDiferencial(BigDecimal.ZERO);
        afipContext.setCodigoObraSocial(afipObraSocial);
        afipContext.setCantidadAdherentes(0);
        afipContext.setAporteAdicionalOS(afipAporteAdicionalOS);
        afipContext.setContribucionAdicionalOS(BigDecimal.ZERO);
        afipContext.setBaseCalculoDiferencialAportesOSyFSR(afipBaseCalculoDiferencialAportesOSyFSR);
        afipContext.setBaseCalculoDiferencialOSyFSR(afipBaseCalculoDiferencialOSyFSR);
        afipContext.setBaseCalculoDiferencialLRT(afipCapitalLRT);
        afipContext.setRemuneracionMaternidadANSeS(BigDecimal.ZERO);
        afipContext.setRemuneracionBruta(importeBruto);
        afipContext.setBaseImponible1(afipRemunerativo01);
        afipContext.setBaseImponible2(afipRemunerativo02);
        afipContext.setBaseImponible3(afipRemunerativo03);
        afipContext.setBaseImponible4(afipRemunerativo04);
        afipContext.setBaseImponible5(afipRemunerativo05);
        afipContext.setBaseImponible6(BigDecimal.ZERO);
        afipContext.setBaseImponible7(BigDecimal.ZERO);
        afipContext.setBaseImponible8(afipRemunerativo08);
        afipContext.setBaseImponible9(importeRemunerativo);
        afipContext.setBaseParaElCalculoDiferencialDeAporteDeSeguridadSocial(BigDecimal.ZERO);
        afipContext.setBaseParaElCalculoDiferencialDeContribucionesDeSeguridadSocial(BigDecimal.ZERO);
        afipContext.setBaseImponible10(afipRemunerativo10);
        afipContext.setImporteDetraer(afipImporteDetraer);

        return afipContext;
    }

    private static um.haberes.core.hexagonal.personas.persona.domain.model.Persona toPersona(um.haberes.core.hexagonal.liquidaciones.liquidacion.domain.model.PersonaLiquidacion origen) {
        return um.haberes.core.hexagonal.personas.persona.domain.model.Persona.builder()
                .legajoId(origen.getLegajoId())
                .documento(origen.getDocumento())
                .apellido(origen.getApellido())
                .nombre(origen.getNombre())
                .nacimiento(origen.getNacimiento())
                .altaDocente(origen.getAltaDocente())
                .ajusteDocente(origen.getAjusteDocente())
                .altaAdministrativa(origen.getAltaAdministrativa())
                .ajusteAdministrativo(origen.getAjusteAdministrativo())
                .altaEtec(origen.getAltaEtec())
                .estadoCivil(origen.getEstadoCivil())
                .situacionId(origen.getSituacionId())
                .reemplazoDesarraigo(origen.getReemplazoDesarraigo())
                .mitadDesarraigo(origen.getMitadDesarraigo())
                .cuil(origen.getCuil())
                .posgrado(origen.getPosgrado())
                .estado(origen.getEstado())
                .liquida(origen.getLiquida())
                .estadoAfip(origen.getEstadoAfip())
                .dependenciaId(origen.getDependenciaId())
                .salida(origen.getSalida())
                .obraSocial(origen.getObraSocial())
                .actividadAfip(origen.getActividadAfip())
                .localidadAfip(origen.getLocalidadAfip())
                .situacionAfip(origen.getSituacionAfip())
                .modeloContratacionAfip(origen.getModeloContratacionAfip())
                .build();
    }

}
