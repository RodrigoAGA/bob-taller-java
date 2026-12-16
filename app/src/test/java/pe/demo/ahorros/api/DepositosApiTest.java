package pe.demo.ahorros.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de API para POST /api/cuentas/{numero}/depositos.
 * Cada método cubre un criterio de aceptación de la historia de usuario.
 * @Transactional garantiza que cada prueba deje la base de datos como estaba.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DepositosApiTest {

    @Autowired
    MockMvc mvc;

    // ------------------------------------------------------------------ //
    // TC-01  depósito válido suma el monto al saldo                       //
    // cuenta 001-0000101, saldo 850.00, depósito 500.00                   //
    // saldo esperado = 1350.00                                            //
    // ------------------------------------------------------------------ //
    @Test
    void tc01_depositoValido_sumaMontoAlSaldo() throws Exception {
        mvc.perform(post("/api/cuentas/001-0000101/depositos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\": 500.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldo").value(closeTo(1350.00, 0.001)));
    }

    // ------------------------------------------------------------------ //
    // TC-02  falta el campo monto → 400                                   //
    // ------------------------------------------------------------------ //
    @Test
    void tc02_faltaCampoMonto_retorna400() throws Exception {
        mvc.perform(post("/api/cuentas/001-0000101/depositos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").exists())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    // ------------------------------------------------------------------ //
    // TC-03  monto nulo (campo "monto" explícito en null) → 400           //
    // ------------------------------------------------------------------ //
    @Test
    void tc03_montoExplicitoNull_retorna400() throws Exception {
        mvc.perform(post("/api/cuentas/001-0000101/depositos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\": null}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").exists())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    // ------------------------------------------------------------------ //
    // TC-04  monto negativo → 400                                         //
    // ------------------------------------------------------------------ //
    @Test
    void tc04_montoNegativo_retorna400() throws Exception {
        mvc.perform(post("/api/cuentas/001-0000101/depositos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\": -100.00}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").exists())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    // ------------------------------------------------------------------ //
    // TC-05  cuenta inexistente → 404                                     //
    // ------------------------------------------------------------------ //
    @Test
    void tc05_cuentaInexistente_retorna404() throws Exception {
        mvc.perform(post("/api/cuentas/001-9999999/depositos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\": 100.00}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").exists())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    // ------------------------------------------------------------------ //
    // TC-06  depósito en una cuenta no modifica el saldo de otra cuenta   //
    // cuenta 001-0000101 (saldo 850.00) no se ve afectada por depósito   //
    // en cuenta 001-0000102 (saldo 4520.50)                               //
    // ------------------------------------------------------------------ //
    @Test
    void tc06_depositoEnUnaCuenta_noModificaOtraCuenta() throws Exception {
        mvc.perform(post("/api/cuentas/001-0000102/depositos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\": 200.00}"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/cuentas/001-0000101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldo").value(closeTo(850.00, 0.001)));
    }
}
