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
 * Demuestra la vulnerabilidad SQL Injection en GET /api/cuentas/buscar.
 * TC-01 pasa con la implementación original (concatenación directa).
 * TC-02 y TC-03 fallan porque la concatenación permite inyección SQL.
 * Tras corregir ReporteCuentasDao con parámetros preparados, los tres deben pasar.
 */
@SpringBootTest
@AutoConfigureMockMvc
class BusquedaApiTest {

    @Autowired
    MockMvc mvc;

    // ------------------------------------------------------------------ //
    // TC-01: búsqueda legítima — "Quispe" devuelve exactamente 1 cuenta   //
    // ------------------------------------------------------------------ //
    @Test
    void tc01_busquedaLegitima_retornaUnaCuenta() throws Exception {
        mvc.perform(get("/api/cuentas/buscar").param("titular", "Quispe"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    // ------------------------------------------------------------------ //
    // TC-02: inyección SQL clásica — OR '1'='1' debe devolver 0 cuentas,  //
    // no toda la tabla. Con concatenación directa devuelve todas las       //
    // cuentas → el test falla, demostrando la vulnerabilidad.             //
    // ------------------------------------------------------------------ //
    @Test
    void tc02_inyeccionSql_orSiempreVerdadero_retornaCero() throws Exception {
        mvc.perform(get("/api/cuentas/buscar").param("titular", "zzz' OR '1'='1' --"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ------------------------------------------------------------------ //
    // TC-03: apóstrofe legítimo — "O'Brien" debe responder 200 y          //
    // devolver 0 cuentas (el nombre no existe), sin romper la consulta.   //
    // Con concatenación directa produce un error SQL 500 → el test falla. //
    // ------------------------------------------------------------------ //
    @Test
    void tc03_apostrofeLegitimo_responde200YDevuelveCero() throws Exception {
        mvc.perform(get("/api/cuentas/buscar").param("titular", "O'Brien"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
