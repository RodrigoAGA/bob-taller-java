package pe.demo.ahorros.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "CUENTA")
public class Cuenta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "NUMERO", unique = true, nullable = false)
    private String numero;

    @Column(name = "TITULAR", nullable = false)
    private String titular;

    // AHO = ahorro simple, AHP = ahorro programado, CTS = deposito CTS
    @Column(name = "TIPO", nullable = false)
    private String tipo;

    @Column(name = "SALDO")
    private double saldo;

    @Column(name = "FECHA_APERTURA")
    private LocalDate fechaApertura;

    @Column(name = "ESTADO")
    private String estado;

    public Long getId() { return id; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public String getTitular() { return titular; }
    public void setTitular(String titular) { this.titular = titular; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public double getSaldo() { return saldo; }
    public void setSaldo(double saldo) { this.saldo = saldo; }
    public LocalDate getFechaApertura() { return fechaApertura; }
    public void setFechaApertura(LocalDate fechaApertura) { this.fechaApertura = fechaApertura; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
