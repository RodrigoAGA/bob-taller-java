package pe.demo.ahorros.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias puras para {@link GlobalExceptionHandler}.
 * Se instancia directamente sin levantar contexto Spring.
 * Verifica que cada handler produce el JSON correcto (codigo, mensaje,
 * saldoDisponible cuando aplica) y el código HTTP adecuado.
 */
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    // ─── handleNegocio ───────────────────────────────────────────────────────

    // TC-01  NegocioException genérica → body contiene "codigo" correcto
    @Test
    void tc01_handleNegocio_negocioException_bodyContieneCodigo() {
        // Arrange
        NegocioException ex = new NegocioException(
                HttpStatus.UNPROCESSABLE_ENTITY, "CUENTA_INACTIVA", "Cuenta inactiva");

        // Act
        ResponseEntity<Map<String, Object>> response = handler.handleNegocio(ex);

        // Assert
        assertEquals("CUENTA_INACTIVA", response.getBody().get("codigo"));
    }

    // TC-02  NegocioException genérica → body contiene "mensaje" correcto
    @Test
    void tc02_handleNegocio_negocioException_bodyContieneMensaje() {
        // Arrange
        NegocioException ex = new NegocioException(
                HttpStatus.UNPROCESSABLE_ENTITY, "CUENTA_INACTIVA", "Cuenta inactiva");

        // Act
        ResponseEntity<Map<String, Object>> response = handler.handleNegocio(ex);

        // Assert
        assertEquals("Cuenta inactiva", response.getBody().get("mensaje"));
    }

    // TC-03  NegocioException genérica → status HTTP del response coincide con el de la excepción
    @Test
    void tc03_handleNegocio_negocioException_statusHttpEsElDeLaExcepcion() {
        // Arrange
        NegocioException ex = new NegocioException(
                HttpStatus.UNPROCESSABLE_ENTITY, "CUENTA_INACTIVA", "Cuenta inactiva");

        // Act
        ResponseEntity<Map<String, Object>> response = handler.handleNegocio(ex);

        // Assert
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());
    }

    // TC-04  NegocioException genérica → body NO contiene clave "saldoDisponible"
    @Test
    void tc04_handleNegocio_negocioException_bodyNoContieneSaldoDisponible() {
        // Arrange
        NegocioException ex = new NegocioException(
                HttpStatus.UNPROCESSABLE_ENTITY, "CUENTA_INACTIVA", "Cuenta inactiva");

        // Act
        ResponseEntity<Map<String, Object>> response = handler.handleNegocio(ex);

        // Assert
        assertFalse(response.getBody().containsKey("saldoDisponible"));
    }

    // TC-05  SaldoInsuficienteException → body contiene "saldoDisponible" con valor correcto
    @Test
    void tc05_handleNegocio_saldoInsuficiente_bodyContieneSaldoDisponible() {
        // Arrange
        SaldoInsuficienteException ex = new SaldoInsuficienteException(850.00);

        // Act
        ResponseEntity<Map<String, Object>> response = handler.handleNegocio(ex);

        // Assert
        assertTrue(response.getBody().containsKey("saldoDisponible"));
        assertEquals(850.00, (Double) response.getBody().get("saldoDisponible"), 0.0001);
    }

    // TC-06  SaldoInsuficienteException → status HTTP es 422
    @Test
    void tc06_handleNegocio_saldoInsuficiente_statusHttpEs422() {
        // Arrange
        SaldoInsuficienteException ex = new SaldoInsuficienteException(100.0);

        // Act
        ResponseEntity<Map<String, Object>> response = handler.handleNegocio(ex);

        // Assert
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());
    }

    // TC-07  SaldoInsuficienteException → "codigo" es "SALDO_INSUFICIENTE"
    @Test
    void tc07_handleNegocio_saldoInsuficiente_codigoEsSaldoInsuficiente() {
        // Arrange
        SaldoInsuficienteException ex = new SaldoInsuficienteException(0.0);

        // Act
        ResponseEntity<Map<String, Object>> response = handler.handleNegocio(ex);

        // Assert
        assertEquals("SALDO_INSUFICIENTE", response.getBody().get("codigo"));
    }

    // ─── handleNotFound ───────────────────────────────────────────────────────

    // TC-08  IllegalArgumentException → status HTTP es 404
    @Test
    void tc08_handleNotFound_illegalArgumentException_statusHttpEs404() {
        // Arrange
        IllegalArgumentException ex = new IllegalArgumentException("Cuenta 001-9999999 no existe");

        // Act
        ResponseEntity<Map<String, Object>> response = handler.handleNotFound(ex);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    // TC-09  IllegalArgumentException → "codigo" es "CUENTA_NO_ENCONTRADA"
    @Test
    void tc09_handleNotFound_illegalArgumentException_codigoEsCuentaNoEncontrada() {
        // Arrange
        IllegalArgumentException ex = new IllegalArgumentException("Cuenta no existe");

        // Act
        ResponseEntity<Map<String, Object>> response = handler.handleNotFound(ex);

        // Assert
        assertEquals("CUENTA_NO_ENCONTRADA", response.getBody().get("codigo"));
    }

    // TC-10  IllegalArgumentException → "mensaje" es el mensaje de la excepción
    @Test
    void tc10_handleNotFound_illegalArgumentException_bodyContieneMensaje() {
        // Arrange
        IllegalArgumentException ex = new IllegalArgumentException("Cuenta 001-9999999 no existe");

        // Act
        ResponseEntity<Map<String, Object>> response = handler.handleNotFound(ex);

        // Assert
        assertEquals("Cuenta 001-9999999 no existe", response.getBody().get("mensaje"));
    }

    // ─── handleBadRequest ────────────────────────────────────────────────────

    // TC-11  IllegalStateException → status HTTP es 400
    @Test
    void tc11_handleBadRequest_illegalStateException_statusHttpEs400() {
        // Arrange
        IllegalStateException ex = new IllegalStateException("El monto debe ser mayor que cero");

        // Act
        ResponseEntity<Map<String, Object>> response = handler.handleBadRequest(ex);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // TC-12  IllegalStateException → "codigo" es "MONTO_INVALIDO"
    @Test
    void tc12_handleBadRequest_illegalStateException_codigoEsMontoInvalido() {
        // Arrange
        IllegalStateException ex = new IllegalStateException("Monto inválido");

        // Act
        ResponseEntity<Map<String, Object>> response = handler.handleBadRequest(ex);

        // Assert
        assertEquals("MONTO_INVALIDO", response.getBody().get("codigo"));
    }

    // TC-13  IllegalStateException → "mensaje" es el mensaje de la excepción
    @Test
    void tc13_handleBadRequest_illegalStateException_bodyContieneMensaje() {
        // Arrange
        IllegalStateException ex = new IllegalStateException("El monto debe ser mayor que cero");

        // Act
        ResponseEntity<Map<String, Object>> response = handler.handleBadRequest(ex);

        // Assert
        assertEquals("El monto debe ser mayor que cero", response.getBody().get("mensaje"));
    }
}
