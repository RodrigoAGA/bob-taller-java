package pe.demo.ahorros.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias puras para {@link Cuenta}.
 * Sin Spring — se instancia directamente.
 */
class CuentaTest {

    private Cuenta cuenta;

    @BeforeEach
    void setUp() {
        cuenta = new Cuenta();
    }

    // -------------------------------------------------------------------------
    // TC-01  número de cuenta
    // -------------------------------------------------------------------------

    @Test
    void tc01_setNumero_valorValido_getNumeroRetornaMismoValor() {
        // Arrange
        String numero = "001-0000101";

        // Act
        cuenta.setNumero(numero);

        // Assert
        assertEquals("001-0000101", cuenta.getNumero());
    }

    // -------------------------------------------------------------------------
    // TC-02  titular
    // -------------------------------------------------------------------------

    @Test
    void tc02_setTitular_valorValido_getTitularRetornaMismoValor() {
        // Arrange
        String titular = "Quispe Huaman, Rosa";

        // Act
        cuenta.setTitular(titular);

        // Assert
        assertEquals("Quispe Huaman, Rosa", cuenta.getTitular());
    }

    // -------------------------------------------------------------------------
    // TC-03  tipo de cuenta
    // -------------------------------------------------------------------------

    @Test
    void tc03_setTipo_tipoAHO_getTipoRetornaAHO() {
        // Arrange + Act
        cuenta.setTipo("AHO");

        // Assert
        assertEquals("AHO", cuenta.getTipo());
    }

    @Test
    void tc04_setTipo_tipoAHP_getTipoRetornaAHP() {
        // Arrange + Act
        cuenta.setTipo("AHP");

        // Assert
        assertEquals("AHP", cuenta.getTipo());
    }

    @Test
    void tc05_setTipo_tipoCTS_getTipoRetornaCTS() {
        // Arrange + Act
        cuenta.setTipo("CTS");

        // Assert
        assertEquals("CTS", cuenta.getTipo());
    }

    // -------------------------------------------------------------------------
    // TC-06  saldo
    // -------------------------------------------------------------------------

    @Test
    void tc06_setSaldo_saldoPositivo_getSaldoRetornaMismoValor() {
        // Arrange + Act
        cuenta.setSaldo(850.00);

        // Assert
        assertEquals(850.00, cuenta.getSaldo(), 0.001);
    }

    @Test
    void tc07_setSaldo_saldoCero_getSaldoRetornaCero() {
        // Arrange + Act
        cuenta.setSaldo(0.00);

        // Assert
        assertEquals(0.00, cuenta.getSaldo(), 0.001);
    }

    // -------------------------------------------------------------------------
    // TC-08  estado
    // -------------------------------------------------------------------------

    @Test
    void tc08_setEstado_estadoACT_getEstadoRetornaACT() {
        // Arrange + Act
        cuenta.setEstado("ACT");

        // Assert
        assertEquals("ACT", cuenta.getEstado());
    }

    @Test
    void tc09_setEstado_estadoINA_getEstadoRetornaINA() {
        // Arrange + Act
        cuenta.setEstado("INA");

        // Assert
        assertEquals("INA", cuenta.getEstado());
    }

    // -------------------------------------------------------------------------
    // TC-10  fecha de apertura
    // -------------------------------------------------------------------------

    @Test
    void tc10_setFechaApertura_fechaValida_getFechaAperturaRetornaMismaFecha() {
        // Arrange
        LocalDate hoy = LocalDate.of(2026, 1, 15);

        // Act
        cuenta.setFechaApertura(hoy);

        // Assert
        assertEquals(LocalDate.of(2026, 1, 15), cuenta.getFechaApertura());
    }

    // -------------------------------------------------------------------------
    // TC-11  id inicial nulo (no asignado por JPA)
    // -------------------------------------------------------------------------

    @Test
    void tc11_cuentaNueva_idEsNulo() {
        // Arrange + Act  (cuenta ya instanciada en @BeforeEach)

        // Assert
        assertNull(cuenta.getId());
    }
}
