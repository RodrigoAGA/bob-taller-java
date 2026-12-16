package pe.demo.ahorros.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de repositorio para ReporteCuentasDao.
 * Usa @SpringBootTest con webEnvironment=NONE (H2 en memoria, data.sql cargado automáticamente).
 * @Transactional garantiza que cada prueba deje la base de datos como estaba.
 *
 * Escenarios cubiertos:
 *   TC-01  buscarPorTitular con coincidencia parcial   → devuelve registros con LIKE
 *   TC-02  buscarPorTitular sin coincidencia           → lista vacía
 *   TC-03  buscarPorTitular inyección SQL              → 0 resultados (parámetro preparado)
 *   TC-04  saldosPorTipo agrupa los 3 tipos            → AHO, AHP, CTS presentes
 *   TC-05  saldosPorTipo devuelve exactamente 3 grupos → size == 3
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Transactional
class ReporteCuentasDaoTest {

    @Autowired
    ReporteCuentasDao dao;

    // ------------------------------------------------------------------ //
    // TC-01  buscarPorTitular – coincidencia parcial devuelve registros   //
    // "Quispe" coincide con 'Quispe Huaman, Rosa' → 1 registro           //
    // ------------------------------------------------------------------ //
    @Test
    void tc01_buscarPorTitular_coincidenciaParcial_retornaRegistros() {
        // Arrange
        String titular = "Quispe";

        // Act
        List<Map<String, Object>> resultado = dao.buscarPorTitular(titular);

        // Assert
        assertFalse(resultado.isEmpty(), "Debe encontrar al menos un resultado para 'Quispe'");
        assertEquals(1, resultado.size());
        assertEquals("Quispe Huaman, Rosa", resultado.get(0).get("TITULAR"));
    }

    // ------------------------------------------------------------------ //
    // TC-02  buscarPorTitular – sin coincidencia devuelve lista vacía     //
    // "ZZZNoExiste" no coincide con ningún titular                        //
    // ------------------------------------------------------------------ //
    @Test
    void tc02_buscarPorTitular_sinCoincidencia_retornaListaVacia() {
        // Arrange
        String titular = "ZZZNoExiste";

        // Act
        List<Map<String, Object>> resultado = dao.buscarPorTitular(titular);

        // Assert
        assertTrue(resultado.isEmpty(), "No debe encontrar resultados para un titular inexistente");
    }

    // ------------------------------------------------------------------ //
    // TC-03  buscarPorTitular – inyección SQL clásica retorna 0 cuentas  //
    // La consulta usa parámetros preparados (?), no concatenación directa//
    // ------------------------------------------------------------------ //
    @Test
    void tc03_buscarPorTitular_inyeccionSql_retornaCero() {
        // Arrange
        String titular = "zzz' OR '1'='1' --";

        // Act
        List<Map<String, Object>> resultado = dao.buscarPorTitular(titular);

        // Assert
        assertTrue(resultado.isEmpty(), "Una inyección SQL no debe devolver registros");
    }

    // ------------------------------------------------------------------ //
    // TC-04  saldosPorTipo – resultado incluye los 3 tipos AHO, AHP, CTS //
    // ------------------------------------------------------------------ //
    @Test
    void tc04_saldosPorTipo_contieneTiposAhoAhpCts() {
        // Act
        List<Map<String, Object>> resultado = dao.saldosPorTipo();

        // Assert
        List<String> tipos = resultado.stream()
                .map(row -> (String) row.get("TIPO"))
                .toList();
        assertTrue(tipos.contains("AHO"), "Debe incluir el tipo AHO");
        assertTrue(tipos.contains("AHP"), "Debe incluir el tipo AHP");
        assertTrue(tipos.contains("CTS"), "Debe incluir el tipo CTS");
    }

    // ------------------------------------------------------------------ //
    // TC-05  saldosPorTipo – devuelve exactamente 3 grupos               //
    // data.sql contiene cuentas de tipos AHO, AHP y CTS únicamente       //
    // ------------------------------------------------------------------ //
    @Test
    void tc05_saldosPorTipo_retornaTresGrupos() {
        // Act
        List<Map<String, Object>> resultado = dao.saldosPorTipo();

        // Assert
        assertEquals(3, resultado.size(), "Deben existir exactamente 3 grupos de tipo de cuenta");
    }
}
