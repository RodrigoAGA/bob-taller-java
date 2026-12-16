package pe.demo.ahorros.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias puras para {@link Movimiento}.
 * Sin Spring — se instancia directamente.
 */
class MovimientoTest {

    // -------------------------------------------------------------------------
    // TC-01  constructor parametrizado establece campos correctamente
    // -------------------------------------------------------------------------

    @Test
    void tc01_constructorParametrizado_tipoRET_estableceCamposCorrectamente() {
        // Arrange
        LocalDateTime antes = LocalDateTime.now();

        // Act
        Movimiento mov = new Movimiento("001-0000101", "RET", 200.00);

        // Assert
        assertEquals("001-0000101", mov.getNumeroCuenta());
        assertEquals("RET", mov.getTipo());
        assertEquals(200.00, mov.getMonto(), 0.001);
        assertNotNull(mov.getFecha());
        assertFalse(mov.getFecha().isBefore(antes));
    }

    @Test
    void tc02_constructorParametrizado_tipoDEP_estableceMontoCorrecto() {
        // Arrange + Act
        Movimiento mov = new Movimiento("001-0000102", "DEP", 500.50);

        // Assert
        assertEquals(500.50, mov.getMonto(), 0.001);
        assertEquals("DEP", mov.getTipo());
    }

    @Test
    void tc03_constructorParametrizado_tipoITF_estableceTipoITF() {
        // Arrange + Act
        Movimiento mov = new Movimiento("001-0000101", "ITF", 0.04);

        // Assert
        assertEquals("ITF", mov.getTipo());
        assertEquals(0.04, mov.getMonto(), 0.0001);
    }

    // -------------------------------------------------------------------------
    // TC-04  constructor vacío — campos quedan con valores por defecto
    // -------------------------------------------------------------------------

    @Test
    void tc04_constructorVacio_idEsNulo() {
        // Arrange + Act
        Movimiento mov = new Movimiento();

        // Assert
        assertNull(mov.getId());
    }

    @Test
    void tc05_constructorVacio_numeroCuentaEsNulo() {
        // Arrange + Act
        Movimiento mov = new Movimiento();

        // Assert
        assertNull(mov.getNumeroCuenta());
    }

    @Test
    void tc06_constructorVacio_tipoEsNulo() {
        // Arrange + Act
        Movimiento mov = new Movimiento();

        // Assert
        assertNull(mov.getTipo());
    }

    @Test
    void tc07_constructorVacio_montoEsCero() {
        // Arrange + Act
        Movimiento mov = new Movimiento();

        // Assert
        assertEquals(0.00, mov.getMonto(), 0.0001);
    }

    @Test
    void tc08_constructorVacio_fechaEsNula() {
        // Arrange + Act
        Movimiento mov = new Movimiento();

        // Assert
        assertNull(mov.getFecha());
    }

    // -------------------------------------------------------------------------
    // TC-09  fecha registrada es posterior o igual a la de creación
    // -------------------------------------------------------------------------

    @Test
    void tc09_constructorParametrizado_fechaNoEsFutura() {
        // Arrange
        LocalDateTime despues;

        // Act
        Movimiento mov = new Movimiento("001-0000103", "INT", 12.75);
        despues = LocalDateTime.now();

        // Assert
        assertFalse(mov.getFecha().isAfter(despues));
    }

    // -------------------------------------------------------------------------
    // TC-10  monto cero en constructor parametrizado
    // -------------------------------------------------------------------------

    @Test
    void tc10_constructorParametrizado_montoCero_getMontoCero() {
        // Arrange + Act
        Movimiento mov = new Movimiento("001-0000104", "DEP", 0.00);

        // Assert
        assertEquals(0.00, mov.getMonto(), 0.0001);
    }
}
