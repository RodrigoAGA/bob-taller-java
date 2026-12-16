package pe.demo.ahorros.controller;

import org.springframework.web.bind.annotation.*;
import pe.demo.ahorros.model.Cuenta;
import pe.demo.ahorros.model.Movimiento;
import pe.demo.ahorros.repository.ReporteCuentasDao;
import pe.demo.ahorros.service.CuentaService;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/cuentas")
public class CuentaController {

    private final CuentaService service;
    private final ReporteCuentasDao reportes;

    public CuentaController(CuentaService service, ReporteCuentasDao reportes) {
        this.service = service;
        this.reportes = reportes;
    }

    @GetMapping
    public List<Cuenta> listar() {
        return service.listar();
    }

    @GetMapping("/{numero}")
    public Cuenta obtener(@PathVariable String numero) {
        return service.obtener(numero);
    }

    @GetMapping("/{numero}/movimientos")
    public List<Movimiento> movimientos(@PathVariable String numero) {
        return service.movimientos(numero);
    }

    @PostMapping("/{numero}/depositos")
    public Cuenta depositar(@PathVariable String numero, @RequestBody Map<String, Double> body) {
        Double monto = body.get("monto");
        if (monto == null || monto <= 0) {
            throw new IllegalStateException("El monto debe ser un número mayor a cero");
        }
        return service.depositar(numero, monto);
    }

    @PostMapping("/{numero}/retiros")
    public Cuenta retirar(@PathVariable String numero, @RequestBody Map<String, Double> body) {
        Double monto = body.get("monto");
        if (monto == null || monto <= 0) {
            throw new IllegalStateException("El monto debe ser un número mayor a cero");
        }
        return service.retirar(numero, monto);
    }

    @GetMapping("/{numero}/interes-mes")
    public Map<String, Object> interesDelMes(@PathVariable String numero, @RequestParam(defaultValue = "30") int dias) {
        return Map.of("numero", numero, "dias", dias, "interes", service.interesDelMes(numero, dias));
    }

    @GetMapping("/buscar")
    public List<Map<String, Object>> buscar(@RequestParam String titular) {
        return reportes.buscarPorTitular(titular);
    }

    @GetMapping("/reportes/saldos-por-tipo")
    public List<Map<String, Object>> saldosPorTipo() {
        return reportes.saldosPorTipo();
    }
}
