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
 * Pruebas de API para POST /api/cuentas/{numero}/retiros.
 * Cada método cubre uno o más criterios de aceptación de la historia de usuario.
 * @Transactional garantiza que cada prueba deje la base de datos como estaba.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RetirosApiTest {

    @Autowired
    MockMvc mvc;

    // ------------------------------------------------------------------ //
    // TC-01  CA-1: retiro válido descuenta monto + ITF                    //
    // cuenta 001-0000101, saldo 850.00, retiro 200.00, ITF 0.01           //
    // saldo esperado = 649.99                                              //
    // ------------------------------------------------------------------ //
    @Test
    void tc01_retiroValido_descontaMontoMasItf() throws Exception {
        mvc.perform(post("/api/cuentas/001-0000101/retiros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\": 200.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldo").value(closeTo(649.99, 0.001)));
    }

    // ------------------------------------------------------------------ //
    // TC-02  CA-1: retiro válido monto grande                             //
    // cuenta 001-0000102, saldo 4520.50, retiro 1000.00, ITF 0.05        //
    // saldo esperado = 3520.45                                            //
    // ------------------------------------------------------------------ //
    @Test
    void tc02_retiroValido_montoGrande_itfDosDecimales() throws Exception {
        mvc.perform(post("/api/cuentas/001-0000102/retiros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\": 1000.00}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldo").value(closeTo(3520.45, 0.001)));
    }

    // ------------------------------------------------------------------ //
    // TC-03  CA-2: falta el campo monto → 400                             //
    // ------------------------------------------------------------------ //
    @Test
    void tc03_faltaCampoMonto_retorna400() throws Exception {
        mvc.perform(post("/api/cuentas/001-0000101/retiros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").exists())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    // ------------------------------------------------------------------ //
    // TC-04  CA-2: monto = 0 → 400                                        //
    // ------------------------------------------------------------------ //
    @Test
    void tc04_montoIgualACero_retorna400() throws Exception {
        mvc.perform(post("/api/cuentas/001-0000101/retiros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\": 0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").exists())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    // ------------------------------------------------------------------ //
    // TC-05  CA-2: monto negativo → 400                                   //
    // ------------------------------------------------------------------ //
    @Test
    void tc05_montoNegativo_retorna400() throws Exception {
        mvc.perform(post("/api/cuentas/001-0000101/retiros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\": -50.00}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").exists())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    // ------------------------------------------------------------------ //
    // TC-06  CA-3: cuenta inexistente → 404                               //
    // ------------------------------------------------------------------ //
    @Test
    void tc06_cuentaInexistente_retorna404() throws Exception {
        mvc.perform(post("/api/cuentas/001-9999999/retiros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\": 100.00}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").exists())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    // ------------------------------------------------------------------ //
    // TC-07  CA-4: cuenta inactiva (estado INA) → 422                     //
    // cuenta 001-0000104 (INA, saldo 0.00)                                //
    // ------------------------------------------------------------------ //
    @Test
    void tc07_cuentaInactiva_retorna422() throws Exception {
        mvc.perform(post("/api/cuentas/001-0000104/retiros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\": 1.00}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.codigo").exists())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    // ------------------------------------------------------------------ //
    // TC-08  CA-5: saldo exacto = monto, pero monto + ITF > saldo → 422  //
    // cuenta 001-0000101, saldo 850.00                                    //
    // retiro 850.00, ITF trunc(850*0.00005)=trunc(0.0425)=0.04           //
    // total = 850.04 > 850.00 → saldo insuficiente (caso borde clave)    //
    // ------------------------------------------------------------------ //
    @Test
    void tc08_montoIgualSaldoPeroItfLoSupera_retorna422() throws Exception {
        mvc.perform(post("/api/cuentas/001-0000101/retiros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\": 850.00}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.codigo").exists())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    // ------------------------------------------------------------------ //
    // TC-09  CA-5: monto supera el saldo directamente → 422               //
    // cuenta 001-0000101, saldo 850.00, retiro 900.00                     //
    // ------------------------------------------------------------------ //
    @Test
    void tc09_montoSuperaSaldo_retorna422() throws Exception {
        mvc.perform(post("/api/cuentas/001-0000101/retiros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\": 900.00}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.codigo").exists())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    // ------------------------------------------------------------------ //
    // TC-10  CA-5: monto máximo retirable que sí alcanza con ITF → 200   //
    // cuenta 001-0000101, saldo 850.00                                    //
    // retiro 849.95, ITF trunc(849.95*0.00005)=trunc(0.042497)=0.04     //
    // total = 849.99 ≤ 850.00 → saldo final = 0.01                       //
    // ------------------------------------------------------------------ //
    @Test
    void tc10_montoMaximoRetirableConItf_retorna200YSaldoResidual() throws Exception {
        mvc.perform(post("/api/cuentas/001-0000101/retiros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\": 849.95}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldo").value(closeTo(0.01, 0.001)));
    }

    // ------------------------------------------------------------------ //
    // TC-11  CA-5: respuesta 422 incluye saldo disponible en el body      //
    // cuenta 001-0000101, saldo 850.00, retiro 900.00                     //
    // ------------------------------------------------------------------ //
    @Test
    void tc11_saldoInsuficiente_respuestaIndica_saldoDisponible() throws Exception {
        mvc.perform(post("/api/cuentas/001-0000101/retiros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\": 900.00}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.saldoDisponible").value(closeTo(850.00, 0.001)));
    }

    // ------------------------------------------------------------------ //
    // TC-12  CA-6: rechazo INA no modifica el saldo                       //
    // cuenta 001-0000104 (INA, saldo 0.00): verificar saldo tras el 422  //
    // ------------------------------------------------------------------ //
    @Test
    void tc12_rechazoInactiva_noModificaSaldo() throws Exception {
        mvc.perform(post("/api/cuentas/001-0000104/retiros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\": 1.00}"))
                .andExpect(status().isUnprocessableEntity());

        mvc.perform(get("/api/cuentas/001-0000104"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldo").value(closeTo(0.00, 0.001)));
    }

    // ------------------------------------------------------------------ //
    // TC-13  CA-6: rechazo por saldo insuficiente no modifica el saldo    //
    // cuenta 001-0000101, saldo 850.00, retiro 900.00                     //
    // ------------------------------------------------------------------ //
    @Test
    void tc13_rechazoSaldoInsuficiente_noModificaSaldo() throws Exception {
        mvc.perform(post("/api/cuentas/001-0000101/retiros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\": 900.00}"))
                .andExpect(status().isUnprocessableEntity());

        mvc.perform(get("/api/cuentas/001-0000101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldo").value(closeTo(850.00, 0.001)));
    }

    // ------------------------------------------------------------------ //
    // TC-14  CA-7: error 400 responde JSON con "codigo" y "mensaje"       //
    // ------------------------------------------------------------------ //
    @Test
    void tc14_error400_tieneCodigoYMensaje() throws Exception {
        mvc.perform(post("/api/cuentas/001-0000101/retiros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\": 0}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.codigo").exists())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    // ------------------------------------------------------------------ //
    // TC-15  CA-7: error 404 responde JSON con "codigo" y "mensaje"       //
    // ------------------------------------------------------------------ //
    @Test
    void tc15_error404_tieneCodigoYMensaje() throws Exception {
        mvc.perform(post("/api/cuentas/001-9999999/retiros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\": 100.00}"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.codigo").exists())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    // ------------------------------------------------------------------ //
    // TC-16  CA-7: error 422 responde JSON con "codigo" y "mensaje"       //
    // ------------------------------------------------------------------ //
    @Test
    void tc16_error422_tieneCodigoYMensaje() throws Exception {
        mvc.perform(post("/api/cuentas/001-0000104/retiros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"monto\": 1.00}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.codigo").exists())
                .andExpect(jsonPath("$.mensaje").exists());
    }
}
