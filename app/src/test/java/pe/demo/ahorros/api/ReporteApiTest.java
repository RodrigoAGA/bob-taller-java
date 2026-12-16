package pe.demo.ahorros.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de API para GET /api/cuentas/reportes/saldos-por-tipo.
 * Verifica que el reporte de saldos agrupado por tipo responda correctamente.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ReporteApiTest {

    @Autowired
    MockMvc mvc;

    // ------------------------------------------------------------------ //
    // TC-01  el endpoint responde 200 con lista no vacía                  //
    // Los datos de prueba tienen 3 tipos: AHO, AHP, CTS                   //
    // ------------------------------------------------------------------ //
    @Test
    void tc01_saldosPorTipo_retorna200ConListaNoVacia() throws Exception {
        mvc.perform(get("/api/cuentas/reportes/saldos-por-tipo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThan(0))));
    }

    // ------------------------------------------------------------------ //
    // TC-02  la respuesta incluye los 3 tipos de cuenta: AHO, AHP, CTS   //
    // ------------------------------------------------------------------ //
    @Test
    void tc02_saldosPorTipo_incluyeTiposAhoAhpYCts() throws Exception {
        mvc.perform(get("/api/cuentas/reportes/saldos-por-tipo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].TIPO", hasItems("AHO", "AHP", "CTS")));
    }
}
