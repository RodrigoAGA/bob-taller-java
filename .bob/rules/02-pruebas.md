# Pruebas del proyecto

- Las pruebas usan JUnit 6 (JUnit Jupiter): importa `org.junit.jupiter.api.Test` y las aserciones de
  `org.junit.jupiter.api.Assertions`. No uses JUnit 4 (`org.junit.Test`, `org.junit.Assert`).
- Las pruebas van en `app/src/test/java/`, en el mismo paquete que la clase que prueban.
- Para comparar montos `BigDecimal`, usa `compareTo` o `assertEquals` con la misma escala.
- Ejecuta las pruebas con el Maven Wrapper desde `app/` (`./mvnw test` o `.\mvnw.cmd test`).
- Pruebas de API: `@SpringBootTest` con `@AutoConfigureMockMvc` y `MockMvc`. En Spring Boot 4 la
  anotación está en `org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc` (ya no en
  `org.springframework.boot.test.autoconfigure.web.servlet`). El código 422 se valida con
  `status().isUnprocessableContent()`.
- Si la prueba modifica datos (depósitos, retiros), anota la clase con `@Transactional` para que cada
  prueba deje la base como estaba.
- La cobertura se mide con JaCoCo al ejecutar `test`: el reporte queda en
  `app/target/site/jacoco/index.html`.
