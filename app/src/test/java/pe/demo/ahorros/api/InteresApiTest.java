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
 * Pruebas de API para GET /api/cuentas/{numero}/interes-mes.
 * Verifica que el cálculo de interés proyectado se devuelva correctamente
 * para los distintos tipos de cuenta (AHO, AHP, CTS).
 */
@SpringBootTest
@AutoConfigureMockMvc
class InteresApiTest {

    @Autowired
    MockMvc mvc;

    // ------------------------------------------------------------------ //
    // TC-01  cuenta AHO con saldo < 1000 → tasa 0, interes = 0            //
    // cuenta 001-0000104 (INA, saldo 0.00): saldo < 1000 → tasa = 0      //
    // ------------------------------------------------------------------ //
    @Test
    void tc01_cuentaAhoSaldoMenorMil_interesEsCero() throws Exception {
        mvc.perform(get("/api/cuentas/001-0000104/interes-mes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numero").value("001-0000104"))
                .andExpect(jsonPath("$.interes").value(closeTo(0.0, 0.001)));
    }

    // ------------------------------------------------------------------ //
    // TC-02  cuenta AHO con saldo entre 1000 y 10000 → interes > 0        //
    // cuenta 001-0000102, saldo 4520.50, tipo AHO, tasa t1=1.5%           //
    // interes proyectado a 30 días > 0                                    //
    // ------------------------------------------------------------------ //
    @Test
    void tc02_cuentaAhoSaldoEntreMilYDiezMil_interesEsPositivo() throws Exception {
        mvc.perform(get("/api/cuentas/001-0000102/interes-mes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numero").value("001-0000102"))
                .andExpect(jsonPath("$.interes").value(greaterThan(0.0)));
    }

    // ------------------------------------------------------------------ //
    // TC-03  cuenta AHP → tasa fija t3=3.5%, interes > 0                  //
    // cuenta 002-0000201, saldo 3200.00, tipo AHP, sin retiros            //
    // ------------------------------------------------------------------ //
    @Test
    void tc03_cuentaAhp_interesEsPositivo() throws Exception {
        mvc.perform(get("/api/cuentas/002-0000201/interes-mes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numero").value("002-0000201"))
                .andExpect(jsonPath("$.interes").value(greaterThan(0.0)));
    }

    // ------------------------------------------------------------------ //
    // TC-04  cuenta CTS → tasa t4=5%, interes > 0                         //
    // cuenta 003-0000301, saldo 12750.80, tipo CTS                        //
    // ------------------------------------------------------------------ //
    @Test
    void tc04_cuentaCts_interesEsPositivo() throws Exception {
        mvc.perform(get("/api/cuentas/003-0000301/interes-mes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numero").value("003-0000301"))
                .andExpect(jsonPath("$.interes").value(greaterThan(0.0)));
    }

    // ------------------------------------------------------------------ //
    // TC-05  cuenta inexistente → 404                                     //
    // ------------------------------------------------------------------ //
    @Test
    void tc05_cuentaInexistente_retorna404() throws Exception {
        mvc.perform(get("/api/cuentas/001-9999999/interes-mes"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").exists())
                .andExpect(jsonPath("$.mensaje").exists());
    }
}
