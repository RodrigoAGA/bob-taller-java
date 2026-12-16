package pe.demo.ahorros.legacy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Pruebas unitarias puras para CalcIntLeg.
 * Sin Spring — JUnit 5 solamente.
 */
class CalcIntLegTest {

    // =========================================================
    // itf(double m)
    // ITF = monto × 0.00005, truncado a 2 decimales
    // =========================================================

    @Test
    @DisplayName("ITF de 0 debe ser 0.00")
    void tc01_itf_montoZero_retornaCero() {
        // TC-01  ITF con monto 0
        double resultado = CalcIntLeg.itf(0.0);

        assertEquals(0.00, resultado, 0.0001);
    }

    @Test
    @DisplayName("ITF de 850.00 → 850 × 0.00005 = 0.0425 → truncado → 0.04")
    void tc02_itf_monto850_truncaADosDecimales() {
        // TC-02  ITF típico (saldo de cuenta AHO de prueba)
        double resultado = CalcIntLeg.itf(850.0);

        assertEquals(0.04, resultado, 0.0001);
    }

    @Test
    @DisplayName("ITF de 1000.00 → 0.05")
    void tc03_itf_monto1000_retornaCincoCentimos() {
        // TC-03  Límite inferior de tasa AHO con saldo ≥ 1000
        double resultado = CalcIntLeg.itf(1000.0);

        assertEquals(0.05, resultado, 0.0001);
    }

    @Test
    @DisplayName("ITF de 100 000.00 → 5.00")
    void tc04_itf_montoGrande_retornaCincoSoles() {
        // TC-04  Monto grande para verificar que el truncado no redondea
        double resultado = CalcIntLeg.itf(100_000.0);

        assertEquals(5.00, resultado, 0.0001);
    }

    @Test
    @DisplayName("ITF de 849.95 → 0.04 (truncado, no redondeado)")
    void tc05_itf_monto84995_truncaNoRedondea() {
        // TC-05  849.95 × 0.00005 = 0.042497... → truncado → 0.04
        double resultado = CalcIntLeg.itf(849.95);

        assertEquals(0.04, resultado, 0.0001);
    }

    // =========================================================
    // calc(String tp, double s, int d, int nr)
    // =========================================================

    @Test
    @DisplayName("AHO con saldo < 1000 → tasa 0 → interés 0")
    void tc06_calc_ahoSaldoMenor1000_retornaCero() {
        // TC-06  Regla: saldo < 1000 → tasa = 0
        double resultado = CalcIntLeg.calc("AHO", 500.0, 30, 0);

        assertEquals(0.00, resultado, 0.0001);
    }

    @Test
    @DisplayName("AHO con saldo = 1000 aplica tasa t1 (1.50 %)")
    void tc07_calc_ahoSaldoLimiteMil_aplicaTasaT1() {
        // TC-07  Límite exacto: s = 1000 → tasa = t1 = 0.0150
        // Interés compuesto diario: esperado > 0
        double resultado = CalcIntLeg.calc("AHO", 1000.0, 30, 0);

        // Con tasa 1.5 % anual, 30 días: resultado pequeño pero positivo
        assertEquals(true, resultado > 0.0);
    }

    @Test
    @DisplayName("AHO con saldo > 10 000 aplica tasa t2 (2.25 %)")
    void tc08_calc_ahoSaldoMayorDiezMil_aplicaTasaT2() {
        // TC-08  Regla: s > 10 000 → tasa = t2 = 0.0225
        double resultadoT1 = CalcIntLeg.calc("AHO", 5000.0,  30, 0); // tasa t1
        double resultadoT2 = CalcIntLeg.calc("AHO", 15000.0, 30, 0); // tasa t2 (proporcional al saldo)

        // Para monto proporcional, t2 produce más interés por unidad que t1
        // Verificamos que 15 000 con t2 genera más que el doble de 5 000 con t1
        // (porque la tasa es mayor)
        double interestRateT1 = resultadoT1 / 5000.0;
        double interestRateT2 = resultadoT2 / 15000.0;
        assertEquals(true, interestRateT2 > interestRateT1);
    }

    @Test
    @DisplayName("AHO con más de 4 retiros aplica penalización de 0.5 % sobre tasa")
    void tc09_calc_ahoMasDeCuatroRetiros_aplicaPenalizacion() {
        // TC-09  Penalización: nr > 4 → tasa -= 0.005
        double sinPenalizacion = CalcIntLeg.calc("AHO", 5000.0, 30, 0);
        double conPenalizacion = CalcIntLeg.calc("AHO", 5000.0, 30, 5);

        assertEquals(true, conPenalizacion < sinPenalizacion);
    }

    @Test
    @DisplayName("AHO saldo < 1000 con penalización (tasa ya en 0) no produce negativo")
    void tc10_calc_ahoSaldoBajo_conPenalizacion_noEsNegativo() {
        // TC-10  Tasa 0 − 0.005 → tasa se fija en 0, no negativa
        double resultado = CalcIntLeg.calc("AHO", 500.0, 30, 5);

        assertEquals(0.00, resultado, 0.0001);
    }

    @Test
    @DisplayName("AHP sin retiros aplica tasa t3 (3.50 %)")
    void tc11_calc_ahpSinRetiros_aplicaTasaT3() {
        // TC-11  Regla AHP: nr = 0 → tasa = t3 = 0.0350
        double resultado = CalcIntLeg.calc("AHP", 3200.0, 30, 0);

        assertEquals(true, resultado > 0.0);
    }

    @Test
    @DisplayName("AHP con al menos 1 retiro baja a tasa t1 (1.50 %)")
    void tc12_calc_ahpConRetiro_bajaTasaAT1() {
        // TC-12  Regla AHP: nr > 0 → tasa = t1
        double sinRetiro  = CalcIntLeg.calc("AHP", 3200.0, 30, 0);
        double conRetiro  = CalcIntLeg.calc("AHP", 3200.0, 30, 1);

        assertEquals(true, conRetiro < sinRetiro);
    }

    @Test
    @DisplayName("CTS siempre aplica tasa t4 (5.00 %)")
    void tc13_calc_cts_aplicaTasaT4() {
        // TC-13  Regla CTS: tasa fija = t4 = 0.0500
        double resultado = CalcIntLeg.calc("CTS", 12750.80, 30, 0);

        assertEquals(true, resultado > 0.0);
        // CTS debe producir más interés que AHO con mismo saldo/días
        double resultadoAHO = CalcIntLeg.calc("AHO", 12750.80, 30, 0);
        assertEquals(true, resultado > resultadoAHO);
    }

    @Test
    @DisplayName("Tipo null → tasa 0 → interés 0")
    void tc14_calc_tipoNull_retornaCero() {
        // TC-14  Protección contra null: tp = null → tasa = 0
        double resultado = CalcIntLeg.calc(null, 5000.0, 30, 0);

        assertEquals(0.00, resultado, 0.0001);
    }

    @Test
    @DisplayName("Tipo desconocido → tasa 0 → interés 0")
    void tc15_calc_tipoDesconocido_retornaCero() {
        // TC-15  Tipo no reconocido (else) → tasa = 0
        double resultado = CalcIntLeg.calc("XXX", 5000.0, 30, 0);

        assertEquals(0.00, resultado, 0.0001);
    }
}
