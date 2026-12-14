package pe.demo.ahorros.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.demo.ahorros.model.Cuenta;

import java.util.Optional;

public interface CuentaRepository extends JpaRepository<Cuenta, Long> {

    Optional<Cuenta> findByNumero(String numero);
}
