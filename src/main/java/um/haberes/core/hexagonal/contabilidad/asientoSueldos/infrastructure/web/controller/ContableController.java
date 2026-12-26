/**
 * 
 */
package um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.imputacion.ImputacionIndividualResponse;
import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.web.dto.CuentaMovimientoResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import um.haberes.core.hexagonal.contabilidad.asientoSueldos.infrastructure.service.ContableService;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * @author daniel
 *
 */
@RestController
@RequestMapping("/api/haberes/core/contable")
@RequiredArgsConstructor
public class ContableController {

	private final ContableService service;

	@GetMapping("/generatelegajo/{legajoId}/{anho}/{mes}")
	public ResponseEntity<Void> generateByLegajo(@PathVariable Long legajoId, @PathVariable Integer anho,
			@PathVariable Integer mes) {
		service.generateByLegajo(legajoId, anho, mes);
		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}

	@GetMapping("/imputacion-individual/{legajoId}/{anho}/{mes}")
	public ResponseEntity<ImputacionIndividualResponse> getImputacionIndividual(@PathVariable Long legajoId,
			@PathVariable Integer anho, @PathVariable Integer mes) {
		return ResponseEntity.ok(service.getImputacionIndividual(legajoId, anho, mes));
	}

	@DeleteMapping("/deletelegajo/{legajoId}/{anho}/{mes}")
	public ResponseEntity<Void> deleteAllByLegajo(@PathVariable Long legajoId, @PathVariable Integer anho,
			@PathVariable Integer mes) {
		service.deleteAllByLegajo(legajoId, anho, mes);
		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}

	@DeleteMapping("/deleteperiodo/{anho}/{mes}")
	public ResponseEntity<Void> deleteAllByPeriodo(@PathVariable Integer anho, @PathVariable Integer mes) {
		service.deleteAllByPeriodo(anho, mes);
		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}

	@GetMapping("/asiento/{fechaContable}/{ordenContable}")
	public ResponseEntity<List<CuentaMovimientoResponse>> findAllByAsiento(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fechaContable, @PathVariable Integer ordenContable) {
		return new ResponseEntity<>(service.findAllByAsiento(fechaContable, ordenContable).stream()
				.map(m -> CuentaMovimientoResponse.from(m)).toList(), HttpStatus.OK);
	}

}
