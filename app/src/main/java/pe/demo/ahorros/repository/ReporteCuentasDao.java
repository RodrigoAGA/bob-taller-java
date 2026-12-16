package pe.demo.ahorros.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * Consultas para los reportes del area de Ahorros.
 */
@Repository
public class ReporteCuentasDao {

    private final JdbcTemplate jdbc;

    public ReporteCuentasDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Map<String, Object>> buscarPorTitular(String titular) {
        String sql = "SELECT NUMERO, TITULAR, TIPO, SALDO FROM CUENTA WHERE TITULAR LIKE ?";
        return jdbc.queryForList(sql, "%" + titular + "%");
    }

    public List<Map<String, Object>> saldosPorTipo() {
        return jdbc.queryForList("SELECT TIPO, COUNT(*) AS CUENTAS, SUM(SALDO) AS SALDO_TOTAL FROM CUENTA GROUP BY TIPO");
    }
}
