# Pruebas del proyecto

- Las pruebas usan JUnit 6 (JUnit Jupiter): importa `org.junit.jupiter.api.Test` y las aserciones de
  `org.junit.jupiter.api.Assertions`. No uses JUnit 4 (`org.junit.Test`, `org.junit.Assert`).
- Las pruebas van en `app/src/test/java/`, en el mismo paquete que la clase que prueban.
- Para comparar montos `BigDecimal`, usa `compareTo` o `assertEquals` con la misma escala.
- Ejecuta las pruebas con el Maven Wrapper desde `app/` (`./mvnw test` o `.\mvnw.cmd test`).
