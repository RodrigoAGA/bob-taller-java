package pe.demo.ahorros.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias puras para {@link NegocioException}.
 * Sin Spring — se instancia directamente.
 */
class NegocioExceptionTest {

    // TC-01  Constructor: almacena status, codigo y mensaje correctamente
    @Test
    void tc01_constructor_almacenaStatusCodigoYMensaje() {
        // Arrange + Act
        NegocioException ex = new NegocioException(
                HttpStatus.NOT_FOUND, "CUENTA_NO_ENCONTRADA", "La cuenta no existe");

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        assertEquals("CUENTA_NO_ENCONTRADA", ex.getCodigo());
        assertEquals("La cuenta no existe", ex.getMessage());
    }

    // TC-02  getStatus: devuelve el HttpStatus exacto pasado en el constructor
    @Test
    void tc02_getStatus_devuelveHttpStatusDelConstructor() {
        // Arrange + Act
        NegocioException ex = new NegocioException(
                HttpStatus.UNPROCESSABLE_ENTITY, "CUENTA_INACTIVA", "Cuenta inactiva");

        // Assert
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, ex.getStatus());
    }

    // TC-03  getCodigo: devuelve el codigo exacto pasado en el constructor
    @Test
    void tc03_getCodigo_devuelveCodigoDelConstructor() {
        // Arrange + Act
        NegocioException ex = new NegocioException(
                HttpStatus.BAD_REQUEST, "MONTO_INVALIDO", "Monto inválido");

        // Assert
        assertEquals("MONTO_INVALIDO", ex.getCodigo());
    }

    // TC-04  getMessage: devuelve el mensaje pasado como tercer argumento
    @Test
    void tc04_getMessage_devuelveMensajeDelConstructor() {
        // Arrange + Act
        NegocioException ex = new NegocioException(
                HttpStatus.BAD_REQUEST, "CODIGO", "Mensaje de prueba");

        // Assert
        assertEquals("Mensaje de prueba", ex.getMessage());
    }

    // TC-05  Es subclase de RuntimeException (no obliga a catch)
    @Test
    void tc05_negocioException_esSubclaseDeRuntimeException() {
        // Arrange + Act
        NegocioException ex = new NegocioException(
                HttpStatus.NOT_FOUND, "X", "y");

        // Assert
        assertInstanceOf(RuntimeException.class, ex);
    }
}
