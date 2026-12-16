package pe.demo.ahorros.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepción lanzada cuando el saldo disponible no alcanza para cubrir el
 * monto más el ITF. Lleva el saldo disponible para incluirlo en la respuesta.
 */
public class SaldoInsuficienteException extends NegocioException {

    private final double saldoDisponible;

    public SaldoInsuficienteException(double saldoDisponible) {
        super(HttpStatus.UNPROCESSABLE_ENTITY,
                "SALDO_INSUFICIENTE",
                "Saldo insuficiente para realizar el retiro");
        this.saldoDisponible = saldoDisponible;
    }

    public double getSaldoDisponible() { return saldoDisponible; }
}
