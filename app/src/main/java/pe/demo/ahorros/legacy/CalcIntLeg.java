package pe.demo.ahorros.legacy;

/**
 * Calculo de intereses.
 * Migrado del sistema anterior (2011). No modificar sin coordinar con Contabilidad.
 */
public class CalcIntLeg {

    // tasas anuales
    static double t1 = 0.0150;
    static double t2 = 0.0225;
    static double t3 = 0.0350;
    static double t4 = 0.0500;

    /**
     * Calcula el interes del mes (base 365 dias).
     */
    public static double calc(String tp, double s, int d, int nr) {
        double r = 0;
        double tasa = 0;
        if (tp != null) {
            if (tp.equals("AHO")) {
                if (s < 1000) {
                    tasa = 0;
                } else {
                    if (s <= 10000) {
                        tasa = t1;
                    } else {
                        tasa = t2;
                    }
                }
                if (nr > 4) {
                    tasa = tasa - 0.005;
                    if (tasa < 0) tasa = 0;
                }
            } else if (tp.equals("AHP")) {
                tasa = t3;
                if (nr > 0) {
                    tasa = t1;
                }
            } else if (tp.equals("CTS")) {
                tasa = t4;
            } else {
                tasa = 0;
            }
        }
        // interes compuesto diario
        double tD = Math.pow(1 + tasa, 1.0 / 360) - 1;
        r = s * (Math.pow(1 + tD, d) - 1);
        r = Math.round(r * 100) / 100.0;
        return r;
    }

    /**
     * ITF 0.005% (se trunca a 2 decimales).
     */
    public static double itf(double m) {
        double x = m * 0.00005;
        return ((int) (x * 100)) / 100.0;
    }
}
