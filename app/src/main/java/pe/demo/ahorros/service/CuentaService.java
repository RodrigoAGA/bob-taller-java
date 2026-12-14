package pe.demo.ahorros.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.demo.ahorros.legacy.CalcIntLeg;
import pe.demo.ahorros.model.Cuenta;
import pe.demo.ahorros.model.Movimiento;
import pe.demo.ahorros.repository.CuentaRepository;
import pe.demo.ahorros.repository.MovimientoRepository;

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
        double itf = CalcIntLeg.itf(monto);
        c.setSaldo(c.getSaldo() - monto - itf);
        movimientos.save(new Movimiento(numero, "RET", monto));
        movimientos.save(new Movimiento(numero, "ITF", itf));
        return cuentas.save(c);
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
