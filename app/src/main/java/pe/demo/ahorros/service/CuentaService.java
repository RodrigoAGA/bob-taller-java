package pe.demo.ahorros.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.demo.ahorros.exception.NegocioException;
import pe.demo.ahorros.exception.SaldoInsuficienteException;
import pe.demo.ahorros.legacy.CalcIntLeg;
import pe.demo.ahorros.model.Cuenta;
import pe.demo.ahorros.model.Movimiento;
import pe.demo.ahorros.repository.CuentaRepository;
import pe.demo.ahorros.repository.MovimientoRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CuentaService {

    private final CuentaRepository cuentas;
    private final MovimientoRepository movimientos;

    public CuentaService(CuentaRepository cuentas, MovimientoRepository movimientos) {
        this.cuentas = cuentas;
        this.movimientos = movimientos;
    }

    public List<Cuenta> listar() {
        return cuentas.findAll();
    }

    public Cuenta obtener(String numero) {
        return cuentas.findByNumero(numero)
                .orElseThrow(() -> new IllegalArgumentException("Cuenta no existe: " + numero));
    }

    public List<Movimiento> movimientos(String numero) {
        return movimientos.findByNumeroCuentaOrderByFechaDesc(numero);
    }

    @Transactional
    public Cuenta depositar(String numero, double monto) {
        Cuenta c = obtener(numero);
        c.setSaldo(c.getSaldo() + monto);
        movimientos.save(new Movimiento(numero, "DEP", monto));
        return cuentas.save(c);
    }

    @Transactional
    public Cuenta retirar(String numero, double monto) {
        Cuenta c = obtener(numero);

        // CA-4: cuenta debe estar activa
        if (!"ACT".equals(c.getEstado())) {
            throw new NegocioException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "CUENTA_INACTIVA",
                    "La cuenta no está activa");
        }

        // CA-5: saldo debe cubrir monto + ITF
        double itf = CalcIntLeg.itf(monto);
        double total = monto + itf;
        if (c.getSaldo() < total) {
            throw new SaldoInsuficienteException(roundDos(c.getSaldo()));
        }

        // Redondear a 2 decimales para evitar errores de punto flotante
        double nuevoSaldo = roundDos(c.getSaldo() - total);
        c.setSaldo(nuevoSaldo);
        movimientos.save(new Movimiento(numero, "RET", monto));
        movimientos.save(new Movimiento(numero, "ITF", itf));
        return cuentas.save(c);
    }

    /** Redondea a 2 decimales con HALF_UP. */
    private static double roundDos(double valor) {
        return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    /**
     * Interes que se abonaria a fin de mes, sin registrarlo.
     */
    public double interesDelMes(String numero, int dias) {
        Cuenta c = obtener(numero);
        LocalDateTime inicioMes = LocalDateTime.now().withDayOfMonth(1).toLocalDate().atStartOfDay();
        int retirosMes = (int) movimientos(numero).stream()
                .filter(m -> m.getTipo().equals("RET") && m.getFecha().isAfter(inicioMes))
                .count();
        return CalcIntLeg.calc(c.getTipo(), c.getSaldo(), dias, retirosMes);
    }
}
