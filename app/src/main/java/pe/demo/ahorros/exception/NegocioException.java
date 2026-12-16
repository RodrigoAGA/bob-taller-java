package pe.demo.ahorros.exception;

import org.springframework.http.HttpStatus;

/**
 * Excepción de negocio que lleva el código HTTP con el que debe responderse.
 */
public class NegocioException extends RuntimeException {

    private final HttpStatus status;
    private final String codigo;

    public NegocioException(HttpStatus status, String codigo, String mensaje) {
        super(mensaje);
        this.status = status;
        this.codigo = codigo;
    }

    public HttpStatus getStatus() { return status; }
    public String getCodigo() { return codigo; }
}
