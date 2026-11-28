package pe.edu.upsjb.comercialandina.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {
  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  public record ErrorResponse(
      Instant timestamp,
      int status,
      String error,
      String mensaje,
      String ruta,
      List<String> detalles) {}

  private ResponseEntity<ErrorResponse> error(
      HttpStatus status, String mensaje, HttpServletRequest r, List<String> detalles) {
    return ResponseEntity.status(status)
        .body(
            new ErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                mensaje,
                r.getRequestURI(),
                detalles));
  }

  @ExceptionHandler(NoEncontradoException.class)
  public ResponseEntity<ErrorResponse> noEncontrado(NoEncontradoException e, HttpServletRequest r) {
    return error(HttpStatus.NOT_FOUND, e.getMessage(), r, List.of());
  }

  @ExceptionHandler(ConflictoException.class)
  public ResponseEntity<ErrorResponse> conflicto(ConflictoException e, HttpServletRequest r) {
    return error(HttpStatus.CONFLICT, e.getMessage(), r, List.of());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> validacion(
      MethodArgumentNotValidException e, HttpServletRequest r) {
    return error(
        HttpStatus.BAD_REQUEST,
        "Solicitud invalida",
        r,
        e.getBindingResult().getFieldErrors().stream()
            .map(f -> f.getField() + ": " + f.getDefaultMessage())
            .toList());
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ErrorResponse> restricciones(
      ConstraintViolationException e, HttpServletRequest r) {
    return error(
        HttpStatus.BAD_REQUEST,
        "Solicitud invalida",
        r,
        e.getConstraintViolations().stream()
            .map(v -> v.getPropertyPath() + ": " + v.getMessage())
            .sorted()
            .toList());
  }

  @ExceptionHandler({
    HttpMessageNotReadableException.class,
    MethodArgumentTypeMismatchException.class
  })
  public ResponseEntity<ErrorResponse> formato(Exception e, HttpServletRequest r) {
    return error(
        HttpStatus.BAD_REQUEST, "JSON, fecha, numero o identificador invalido", r, List.of());
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ErrorResponse> integridad(
      DataIntegrityViolationException e, HttpServletRequest r) {
    log.warn("Restriccion de integridad en {}", r.getRequestURI());
    return error(
        HttpStatus.CONFLICT,
        "Conflicto de datos: codigo/documento duplicado o limite de persistencia excedido. No se"
            + " aplicaron cambios.",
        r,
        List.of());
  }

  @ExceptionHandler(ConcurrencyFailureException.class)
  public ResponseEntity<ErrorResponse> concurrencia(
      ConcurrencyFailureException e, HttpServletRequest r) {
    return error(
        HttpStatus.CONFLICT, "Conflicto concurrente; reintente la operacion", r, List.of());
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> inesperado(Exception e, HttpServletRequest r) {
    log.error("Error no esperado en {}", r.getRequestURI(), e);
    return error(
        HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo completar la operacion", r, List.of());
  }
}
