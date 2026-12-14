package pe.demo.ahorros.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "MOVIMIENTO")
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "NUMERO_CUENTA", nullable = false)
    private String numeroCuenta;

    // DEP = deposito, RET = retiro, INT = abono de intereses, ITF = impuesto
    @Column(name = "TIPO", nullable = false)
    private String tipo;

    @Column(name = "MONTO")
    private double monto;

    @Column(name = "FECHA")
    private LocalDateTime fecha;

    public Movimiento() { }

    public Movimiento(String numeroCuenta, String tipo, double monto) {
        this.numeroCuenta = numeroCuenta;
        this.tipo = tipo;
        this.monto = monto;
        this.fecha = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getNumeroCuenta() { return numeroCuenta; }
    public String getTipo() { return tipo; }
    public double getMonto() { return monto; }
    public LocalDateTime getFecha() { return fecha; }
}
