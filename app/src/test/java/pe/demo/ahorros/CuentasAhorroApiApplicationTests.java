package pe.demo.ahorros;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@SpringBootTest
class CuentasAhorroApiApplicationTests {

	// TC-01  Arranque del contexto: Spring Boot levanta sin errores
	@Test
	void tc01_contextLoads_noLanzaExcepcion() {
	}

	// TC-02  Método main: se invoca sin argumentos y no lanza excepción
	// Se usa --server.port=0 para evitar conflicto con el contexto de prueba
	@Test
	void tc02_main_sinArgumentos_noLanzaExcepcion() {
		// Arrange
		String[] args = {"--server.port=0"};

		// Act + Assert
		assertDoesNotThrow(() -> CuentasAhorroApiApplication.main(args));
	}

}
