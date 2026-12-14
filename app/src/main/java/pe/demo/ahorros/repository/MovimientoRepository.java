package pe.demo.ahorros.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.demo.ahorros.model.Movimiento;

import java.util.List;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    List<Movimiento> findByNumeroCuentaOrderByFechaDesc(String numeroCuenta);
}
