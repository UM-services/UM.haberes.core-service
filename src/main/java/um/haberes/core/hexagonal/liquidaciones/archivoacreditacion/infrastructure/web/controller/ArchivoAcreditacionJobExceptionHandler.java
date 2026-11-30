package um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.infrastructure.web.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.exception.ArchivoAcreditacionException;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.exception.ArchivoAcreditacionJobEstadoException;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.exception.ArchivoAcreditacionJobNoEncontradoException;
import um.haberes.core.hexagonal.liquidaciones.archivoacreditacion.application.exception.ContenidoArchivoAcreditacionNoDisponibleException;

@RestControllerAdvice(assignableTypes = { ArchivoAcreditacionJobController.class,
        OrdenPagoAcreditacionController.class })
public class ArchivoAcreditacionJobExceptionHandler {

    @ExceptionHandler(ArchivoAcreditacionJobNoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> noEncontrado(ArchivoAcreditacionJobNoEncontradoException e) {
        return Map.of("detail", e.getMessage());
    }

    @ExceptionHandler(ContenidoArchivoAcreditacionNoDisponibleException.class)
    @ResponseStatus(HttpStatus.GONE)
    public Map<String, String> contenidoNoDisponible(ContenidoArchivoAcreditacionNoDisponibleException e) {
        return Map.of("detail", e.getMessage());
    }

    @ExceptionHandler(ArchivoAcreditacionJobEstadoException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> estadoInvalido(ArchivoAcreditacionJobEstadoException e) {
        return Map.of("detail", e.getMessage());
    }

    @ExceptionHandler(ArchivoAcreditacionException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public Map<String, String> reglaDeNegocio(ArchivoAcreditacionException e) {
        return Map.of("detail", e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> argumentoInvalido(IllegalArgumentException e) {
        return Map.of("detail", e.getMessage());
    }
}
