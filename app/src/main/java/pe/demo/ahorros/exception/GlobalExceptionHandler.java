package pe.demo.ahorros.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manejador global de errores.
 * Convierte excepciones de negocio e infraestructura en respuestas JSON con
 * los campos "codigo" y "mensaje", más "saldoDisponible" cuando aplica.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Errores de negocio explícitos (cuenta inactiva, saldo insuficiente, etc.).
     * NegocioException puede llevar campos extra en su payload.
     */
    @ExceptionHandler(NegocioException.class)
    public ResponseEntity<Map<String, Object>> handleNegocio(NegocioException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("codigo", ex.getCodigo());
        body.put("mensaje", ex.getMessage());
        if (ex instanceof SaldoInsuficienteException saldo) {
            body.put("saldoDisponible", saldo.getSaldoDisponible());
        }
        return ResponseEntity.status(ex.getStatus()).body(body);
    }

    /**
     * Cuenta no encontrada → 404.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(IllegalArgumentException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("codigo", "CUENTA_NO_ENCONTRADA");
        body.put("mensaje", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    /**
     * Validaciones de entrada (monto nulo, cero, negativo) → 400.
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(IllegalStateException ex) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("codigo", "MONTO_INVALIDO");
        body.put("mensaje", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }
}
