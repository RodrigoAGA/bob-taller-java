package pe.demo.ahorros.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias puras para {@link SaldoInsuficienteException}.
 * Sin Spring — se instancia directamente.
 */
class SaldoInsuficienteExceptionTest {

    // TC-01  Constructor: status es 422 UNPROCESSABLE_ENTITY
    @Test
    void tc01_constructor_statusEs422() {
        // Arrange + Act
        SaldoInsuficienteException ex = new SaldoInsuficienteException(500.0);

        // Assert
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, ex.getStatus());
    }

    // TC-02  Constructor: codigo fijo es "SALDO_INSUFICIENTE"
    @Test
    void tc02_constructor_codigoEsSaldoInsuficiente() {
        // Arrange + Act
        SaldoInsuficienteException ex = new SaldoInsuficienteException(100.0);

        // Assert
        assertEquals("SALDO_INSUFICIENTE", ex.getCodigo());
    }

    // TC-03  Constructor: mensaje fijo describe el error de retiro
    @Test
    void tc03_constructor_mensajeDescribeRetiroInsuficiente() {
        // Arrange + Act
        SaldoInsuficienteException ex = new SaldoInsuficienteException(0.0);

        // Assert
        assertEquals("Saldo insuficiente para realizar el retiro", ex.getMessage());
    }

    // TC-04  getSaldoDisponible: devuelve exactamente el valor pasado en el constructor
    @Test
    void tc04_getSaldoDisponible_devuelveValorDelConstructor() {
        // Arrange + Act
        SaldoInsuficienteException ex = new SaldoInsuficienteException(850.00);

        // Assert
        assertEquals(850.00, ex.getSaldoDisponible(), 0.0001);
    }

    // TC-05  getSaldoDisponible: acepta saldo cero
    @Test
    void tc05_getSaldoDisponible_aceptaSaldoCero() {
        // Arrange + Act
        SaldoInsuficienteException ex = new SaldoInsuficienteException(0.0);

        // Assert
        assertEquals(0.0, ex.getSaldoDisponible(), 0.0001);
    }

    // TC-06  Es subclase de NegocioException
    @Test
    void tc06_saldoInsuficienteException_esSubclaseDeNegocioException() {
        // Arrange + Act
        SaldoInsuficienteException ex = new SaldoInsuficienteException(100.0);

        // Assert
        assertInstanceOf(NegocioException.class, ex);
    }
}
