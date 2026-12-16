package pe.demo.ahorros.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.demo.ahorros.exception.NegocioException;
import pe.demo.ahorros.exception.SaldoInsuficienteException;
import pe.demo.ahorros.model.Cuenta;
import pe.demo.ahorros.model.Movimiento;
import pe.demo.ahorros.repository.CuentaRepository;
import pe.demo.ahorros.repository.MovimientoRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CuentaServiceTest {

    @Mock
    CuentaRepository cuentas;

    @Mock
    MovimientoRepository movimientos;

    @InjectMocks
    CuentaService service;

    // ------------------------------------------------------------------ helpers

    private Cuenta cuentaActiva(String numero, String tipo, double saldo) {
        Cuenta c = new Cuenta();
        c.setNumero(numero);
        c.setTitular("Titular Test");
        c.setTipo(tipo);
        c.setSaldo(saldo);
        c.setEstado("ACT");
        return c;
    }

    private Cuenta cuentaInactiva(String numero) {
        Cuenta c = new Cuenta();
        c.setNumero(numero);
        c.setTitular("Titular Test");
        c.setTipo("AHO");
        c.setSaldo(0.0);
        c.setEstado("INA");
        return c;
    }

    // ================================================================== listar

    @Test
    @DisplayName("TC-01  listar devuelve la lista completa del repositorio")
    void tc01_listar_repositorioConDatos_devuelveLista() {
        // Arrange
        List<Cuenta> esperado = List.of(cuentaActiva("001-0000101", "AHO", 850.0));
        when(cuentas.findAll()).thenReturn(esperado);

        // Act
        List<Cuenta> resultado = service.listar();

        // Assert
        assertEquals(esperado, resultado);
        verify(cuentas).findAll();
    }

    // ================================================================== obtener

    @Test
    @DisplayName("TC-02  obtener cuenta existente devuelve la cuenta")
    void tc02_obtener_cuentaExistente_devuelveCuenta() {
        // Arrange
        Cuenta c = cuentaActiva("001-0000101", "AHO", 850.0);
        when(cuentas.findByNumero("001-0000101")).thenReturn(Optional.of(c));

        // Act
        Cuenta resultado = service.obtener("001-0000101");

        // Assert
        assertNotNull(resultado);
        assertEquals("001-0000101", resultado.getNumero());
    }

    @Test
    @DisplayName("TC-03  obtener cuenta inexistente lanza IllegalArgumentException  (CA-3)")
    void tc03_obtener_cuentaInexistente_lanzaIllegalArgumentException() {
        // Arrange
        when(cuentas.findByNumero("001-9999999")).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> service.obtener("001-9999999"));
    }

    // ================================================================== movimientos

    @Test
    @DisplayName("TC-04  movimientos delega en el repositorio y devuelve la lista")
    void tc04_movimientos_cuentaExistente_devuelveListaDelRepositorio() {
        // Arrange
        List<Movimiento> esperados = List.of(new Movimiento("001-0000101", "DEP", 500.0));
        when(movimientos.findByNumeroCuentaOrderByFechaDesc("001-0000101")).thenReturn(esperados);

        // Act
        List<Movimiento> resultado = service.movimientos("001-0000101");

        // Assert
        assertEquals(esperados, resultado);
        verify(movimientos).findByNumeroCuentaOrderByFechaDesc("001-0000101");
    }

    // ================================================================== depositar

    @Test
    @DisplayName("TC-05  depositar suma el monto al saldo  (ruta feliz)")
    void tc05_depositar_cuentaActiva_incrementaSaldo() {
        // Arrange
        Cuenta c = cuentaActiva("001-0000101", "AHO", 850.0);
        when(cuentas.findByNumero("001-0000101")).thenReturn(Optional.of(c));
        when(cuentas.save(any(Cuenta.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Cuenta resultado = service.depositar("001-0000101", 150.0);

        // Assert
        assertEquals(1000.0, resultado.getSaldo(), 0.0001);
    }

    @Test
    @DisplayName("TC-06  depositar registra un movimiento DEP")
    void tc06_depositar_cuentaActiva_registraMovimientoDep() {
        // Arrange
        Cuenta c = cuentaActiva("001-0000101", "AHO", 850.0);
        when(cuentas.findByNumero("001-0000101")).thenReturn(Optional.of(c));
        when(cuentas.save(any(Cuenta.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        service.depositar("001-0000101", 150.0);

        // Assert
        verify(movimientos).save(argThat(m ->
                "DEP".equals(m.getTipo()) && m.getMonto() == 150.0
        ));
    }

    @Test
    @DisplayName("TC-07  depositar en cuenta inexistente lanza IllegalArgumentException  (CA-3)")
    void tc07_depositar_cuentaInexistente_lanzaIllegalArgumentException() {
        // Arrange
        when(cuentas.findByNumero("001-9999999")).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> service.depositar("001-9999999", 100.0));
    }

    // ================================================================== retirar — ruta feliz

    @Test
    @DisplayName("TC-08  retirar válido descuenta monto + ITF del saldo  (CA-1)")
    void tc08_retirar_montoValido_descontaMontoMasItf() {
        // Arrange
        // ITF(200) = 200 * 0.00005 = 0.01 → truncado = 0.01
        // nuevoSaldo = 850 - 200 - 0.01 = 649.99
        Cuenta c = cuentaActiva("001-0000101", "AHO", 850.0);
        when(cuentas.findByNumero("001-0000101")).thenReturn(Optional.of(c));
        when(cuentas.save(any(Cuenta.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Cuenta resultado = service.retirar("001-0000101", 200.0);

        // Assert
        assertEquals(649.99, resultado.getSaldo(), 0.0001);
    }

    @Test
    @DisplayName("TC-09  retirar válido registra movimientos RET e ITF")
    void tc09_retirar_montoValido_registraMovimientosRetEItf() {
        // Arrange
        Cuenta c = cuentaActiva("001-0000101", "AHO", 850.0);
        when(cuentas.findByNumero("001-0000101")).thenReturn(Optional.of(c));
        when(cuentas.save(any(Cuenta.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        service.retirar("001-0000101", 200.0);

        // Assert
        verify(movimientos).save(argThat(m -> "RET".equals(m.getTipo()) && m.getMonto() == 200.0));
        verify(movimientos).save(argThat(m -> "ITF".equals(m.getTipo()) && m.getMonto() == 0.01));
    }

    // ================================================================== retirar — CA-4 cuenta inactiva

    @Test
    @DisplayName("TC-10  retirar rechaza cuenta inactiva con NegocioException  (CA-4)")
    void tc10_retirar_cuentaInactiva_lanzaNegocioException() {
        // Arrange
        Cuenta c = cuentaInactiva("001-0000104");
        when(cuentas.findByNumero("001-0000104")).thenReturn(Optional.of(c));

        // Act + Assert
        NegocioException ex = assertThrows(NegocioException.class,
                () -> service.retirar("001-0000104", 1.0));

        assertEquals("CUENTA_INACTIVA", ex.getCodigo());
    }

    @Test
    @DisplayName("TC-11  retirar en cuenta inactiva no modifica saldo ni registra movimientos  (CA-6)")
    void tc11_retirar_cuentaInactiva_noModificaSaldo() {
        // Arrange
        Cuenta c = cuentaInactiva("001-0000104");
        when(cuentas.findByNumero("001-0000104")).thenReturn(Optional.of(c));

        // Act + Assert
        assertThrows(NegocioException.class, () -> service.retirar("001-0000104", 1.0));

        verify(cuentas, never()).save(any());
        verify(movimientos, never()).save(any());
    }

    // ================================================================== retirar — CA-5 saldo insuficiente

    @Test
    @DisplayName("TC-12  retirar rechaza cuando monto supera saldo  (CA-5)")
    void tc12_retirar_montoSuperaSaldo_lanzaSaldoInsuficienteException() {
        // Arrange
        Cuenta c = cuentaActiva("001-0000101", "AHO", 850.0);
        when(cuentas.findByNumero("001-0000101")).thenReturn(Optional.of(c));

        // Act + Assert
        assertThrows(SaldoInsuficienteException.class,
                () -> service.retirar("001-0000101", 900.0));
    }

    @Test
    @DisplayName("TC-13  retirar rechaza monto = saldo cuando monto + ITF > saldo  (CA-5 borde)")
    void tc13_retirar_montoIgualSaldoPeroItfLoPasa_lanzaSaldoInsuficienteException() {
        // Arrange
        // monto = 850, ITF(850) = 850 * 0.00005 = 0.0425 → truncado = 0.04
        // total = 850.04 > saldo 850 → falla
        Cuenta c = cuentaActiva("001-0000101", "AHO", 850.0);
        when(cuentas.findByNumero("001-0000101")).thenReturn(Optional.of(c));

        // Act + Assert
        SaldoInsuficienteException ex = assertThrows(SaldoInsuficienteException.class,
                () -> service.retirar("001-0000101", 850.0));

        assertEquals(850.0, ex.getSaldoDisponible(), 0.0001);
    }

    @Test
    @DisplayName("TC-14  retirar rechazado por saldo insuficiente no modifica saldo  (CA-6)")
    void tc14_retirar_saldoInsuficiente_noModificaSaldo() {
        // Arrange
        Cuenta c = cuentaActiva("001-0000101", "AHO", 850.0);
        when(cuentas.findByNumero("001-0000101")).thenReturn(Optional.of(c));

        // Act + Assert
        assertThrows(SaldoInsuficienteException.class,
                () -> service.retirar("001-0000101", 900.0));

        verify(cuentas, never()).save(any());
        verify(movimientos, never()).save(any());
    }

    @Test
    @DisplayName("TC-15  retirar cuenta inexistente lanza IllegalArgumentException  (CA-3)")
    void tc15_retirar_cuentaInexistente_lanzaIllegalArgumentException() {
        // Arrange
        when(cuentas.findByNumero("001-9999999")).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> service.retirar("001-9999999", 100.0));
    }

    // ================================================================== interesDelMes

    @Test
    @DisplayName("TC-16  interesDelMes tipo AHO saldo < 1000 devuelve 0  (tasa 0)")
    void tc16_interesDelMes_ahoSaldoMenor1000_devuelveCero() {
        // Arrange
        Cuenta c = cuentaActiva("001-0000101", "AHO", 850.0);
        when(cuentas.findByNumero("001-0000101")).thenReturn(Optional.of(c));
        when(movimientos.findByNumeroCuentaOrderByFechaDesc("001-0000101")).thenReturn(List.of());

        // Act
        double resultado = service.interesDelMes("001-0000101", 30);

        // Assert
        assertEquals(0.0, resultado, 0.0001);
    }

    @Test
    @DisplayName("TC-17  interesDelMes tipo AHO saldo entre 1000 y 10000 devuelve interes positivo")
    void tc17_interesDelMes_ahoSaldoEntre1000Y10000_devuelveInteresPositivo() {
        // Arrange
        Cuenta c = cuentaActiva("001-0000102", "AHO", 4520.50);
        when(cuentas.findByNumero("001-0000102")).thenReturn(Optional.of(c));
        when(movimientos.findByNumeroCuentaOrderByFechaDesc("001-0000102")).thenReturn(List.of());

        // Act
        double resultado = service.interesDelMes("001-0000102", 30);

        // Assert
        assertTrue(resultado > 0.0, "El interés debe ser positivo para AHO con saldo >= 1000");
    }

    @Test
    @DisplayName("TC-18  interesDelMes tipo AHP devuelve interes positivo")
    void tc18_interesDelMes_ahp_devuelveInteresPositivo() {
        // Arrange
        Cuenta c = cuentaActiva("002-0000201", "AHP", 3200.0);
        when(cuentas.findByNumero("002-0000201")).thenReturn(Optional.of(c));
        when(movimientos.findByNumeroCuentaOrderByFechaDesc("002-0000201")).thenReturn(List.of());

        // Act
        double resultado = service.interesDelMes("002-0000201", 30);

        // Assert
        assertTrue(resultado > 0.0, "El interés debe ser positivo para AHP");
    }

    @Test
    @DisplayName("TC-19  interesDelMes tipo CTS devuelve interes positivo")
    void tc19_interesDelMes_cts_devuelveInteresPositivo() {
        // Arrange
        Cuenta c = cuentaActiva("003-0000301", "CTS", 12750.80);
        when(cuentas.findByNumero("003-0000301")).thenReturn(Optional.of(c));
        when(movimientos.findByNumeroCuentaOrderByFechaDesc("003-0000301")).thenReturn(List.of());

        // Act
        double resultado = service.interesDelMes("003-0000301", 30);

        // Assert
        assertTrue(resultado > 0.0, "El interés debe ser positivo para CTS");
    }
}
