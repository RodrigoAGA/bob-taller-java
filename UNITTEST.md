# Estrategia de pruebas unitarias — Cuentas Ahorro API

**Proyecto:** `cuentas-ahorro-api`  
**Stack:** Java 17 · Spring Boot 4.2 · H2 (en memoria) · Maven Wrapper  
**Cobertura actual (base):** aprox. 7 % (solo la prueba de arranque del contexto)  
**Objetivo mínimo:** 70 % de instrucciones (medido con JaCoCo)

---

## 1. Arquitectura del proyecto y componentes a cubrir

```
app/src/main/java/pe/demo/ahorros/
├── CuentasAhorroApiApplication.java   ← Punto de entrada Spring Boot
├── controller/
│   └── CuentaController.java          ← Capa REST (7 endpoints)
├── service/
│   └── CuentaService.java             ← Lógica de negocio
├── repository/
│   ├── CuentaRepository.java          ← Spring Data JPA
│   ├── MovimientoRepository.java      ← Spring Data JPA
│   └── ReporteCuentasDao.java         ← JdbcTemplate (consultas SQL directas)
├── model/
│   ├── Cuenta.java                    ← Entidad JPA (NUMERO, TITULAR, TIPO, SALDO, ESTADO)
│   └── Movimiento.java                ← Entidad JPA (NUMERO_CUENTA, TIPO, MONTO, FECHA)
├── exception/
│   ├── NegocioException.java          ← Excepción base con código HTTP y código de error
│   ├── SaldoInsuficienteException.java← Lleva saldoDisponible en la respuesta
│   └── GlobalExceptionHandler.java    ← @RestControllerAdvice → JSON {codigo, mensaje}
└── legacy/
    └── CalcIntLeg.java                ← Cálculos financieros (ITF + intereses)
```

### Endpoints expuestos

| Método | Ruta | Descripción |
|--------|------|-------------|
| `GET` | `/api/cuentas` | Lista todas las cuentas |
| `GET` | `/api/cuentas/{numero}` | Obtiene una cuenta por número |
| `GET` | `/api/cuentas/{numero}/movimientos` | Movimientos de una cuenta |
| `POST` | `/api/cuentas/{numero}/retiros` | Registra un retiro (con ITF) |
| `POST` | `/api/cuentas/{numero}/depositos` | Registra un depósito |
| `GET` | `/api/cuentas/{numero}/interes-mes` | Calcula el interés proyectado del mes |
| `GET` | `/api/cuentas/buscar?titular=` | Busca cuentas por titular |
| `GET` | `/api/cuentas/reportes/saldos-por-tipo` | Reporte de saldos agrupados por tipo |

### Datos de prueba cargados en H2 (`data.sql`)

| Número | Titular | Tipo | Saldo | Estado |
|--------|---------|------|-------|--------|
| `001-0000101` | Quispe Huaman, Rosa | AHO | 850.00 | ACT |
| `001-0000102` | Mamani Condori, Julio | AHO | 4 520.50 | ACT |
| `001-0000103` | Ccahua Puma, Elena | AHO | 15 200.00 | ACT |
| `002-0000201` | Huaman Sullca, Pedro | AHP | 3 200.00 | ACT |
| `003-0000301` | Choque Tito, Maria | CTS | 12 750.80 | ACT |
| `001-0000104` | Apaza Yupanqui, Luis | AHO | 0.00 | INA |

---

## 2. Enfoque de pruebas por componente

### 2.1 `CalcIntLeg` — pruebas unitarias puras

**Tipo:** JUnit 5, sin Spring. Clase pequeña con lógica pura; ideal para pruebas de unidad rápidas.

| Método | Qué probar |
|--------|-----------|
| `itf(double m)` | Truncado correcto a 2 decimales (0.00005 × monto); valores 0, límite, grande |
| `calc(String, double, int, int)` | Tasas correctas para AHO/AHP/CTS; saldo < 1000 → tasa 0; penalización > 4 retiros; tipo null/desconocido |

**Archivo:** `src/test/java/pe/demo/ahorros/legacy/CalcIntLegTest.java`

Patrón Arrange/Act/Assert sin ninguna anotación de Spring:

```java
@Test
void itf_monto850_truncaADosDecimales() {
    // Arrange + Act
    double resultado = CalcIntLeg.itf(850.0);
    // Assert: 850 × 0.00005 = 0.0425 → truncado → 0.04
    assertEquals(0.04, resultado, 0.0001);
}
```

---

### 2.2 `CuentaService` — pruebas unitarias con mocks

**Tipo:** JUnit 5 + Mockito (incluido en `spring-boot-starter-webmvc-test`). No levanta contexto Spring.

| Escenario | Clase/método | Cobertura esperada |
|-----------|-------------|-------------------|
| Retiro válido descuenta saldo + ITF | `retirar()` | Ruta feliz CA-1 |
| Retiro rechaza cuenta inactiva | `retirar()` → `NegocioException` | CA-4 |
| Retiro rechaza saldo insuficiente (monto > saldo) | `retirar()` → `SaldoInsuficienteException` | CA-5 |
| Retiro rechaza cuando monto + ITF > saldo (caso borde) | `retirar()` → `SaldoInsuficienteException` | CA-5 borde |
| Depósito suma al saldo y registra movimiento | `depositar()` | Ruta feliz |
| Obtener cuenta inexistente lanza excepción | `obtener()` | CA-3 |
| Interés del mes respeta tipo AHO/AHP/CTS | `interesDelMes()` | Delegación a CalcIntLeg |

**Archivo:** `src/test/java/pe/demo/ahorros/service/CuentaServiceTest.java`

Esqueleto de la clase:

```java
@ExtendWith(MockitoExtension.class)
class CuentaServiceTest {

    @Mock CuentaRepository cuentas;
    @Mock MovimientoRepository movimientos;
    @InjectMocks CuentaService service;

    @Test
    void retirar_cuentaInactiva_lanzaNegocioException() {
        Cuenta cuenta = /* cuenta con estado INA */;
        when(cuentas.findByNumero("001-0000104")).thenReturn(Optional.of(cuenta));

        assertThrows(NegocioException.class,
            () -> service.retirar("001-0000104", 1.0));
    }
}
```

---

### 2.3 `GlobalExceptionHandler` — pruebas unitarias del manejador de errores

**Tipo:** JUnit 5 puro; se instancia directamente sin Spring para verificar que el JSON de error
contiene `codigo` y `mensaje`, y que `SaldoInsuficienteException` agrega `saldoDisponible`.

**Archivo:** `src/test/java/pe/demo/ahorros/exception/GlobalExceptionHandlerTest.java`

---

### 2.4 Pruebas de API — capa HTTP completa (`@SpringBootTest` + `MockMvc`)

Estas pruebas levantan el contexto completo de Spring Boot con la base H2 en memoria.
Se usa `@Transactional` en la clase cuando la prueba modifica datos, para que cada método
deje la base como la encontró.

#### Ya cubiertas — `RetirosApiTest` (16 casos)

| ID | Criterio | Cuenta | Monto | HTTP esperado |
|----|----------|--------|-------|---------------|
| TC-01 | CA-1 retiro válido (saldo − monto − ITF) | 001-0000101 | 200.00 | 200 |
| TC-02 | CA-1 monto grande con ITF 2 decimales | 001-0000102 | 1 000.00 | 200 |
| TC-03 | CA-2 falta campo monto | 001-0000101 | — | 400 |
| TC-04 | CA-2 monto = 0 | 001-0000101 | 0 | 400 |
| TC-05 | CA-2 monto negativo | 001-0000101 | −50 | 400 |
| TC-06 | CA-3 cuenta inexistente | 001-9999999 | 100 | 404 |
| TC-07 | CA-4 cuenta inactiva | 001-0000104 | 1.00 | 422 |
| TC-08 | CA-5 monto = saldo, pero saldo < monto + ITF (caso borde) | 001-0000101 | 850.00 | 422 |
| TC-09 | CA-5 monto supera saldo | 001-0000101 | 900.00 | 422 |
| TC-10 | CA-5 máximo retirable con ITF (saldo residual 0.01) | 001-0000101 | 849.95 | 200 |
| TC-11 | CA-5 respuesta 422 incluye `saldoDisponible` | 001-0000101 | 900.00 | 422 |
| TC-12 | CA-6 rechazo INA no modifica saldo | 001-0000104 | 1.00 | 422 |
| TC-13 | CA-6 rechazo saldo insuficiente no modifica saldo | 001-0000101 | 900.00 | 422 |
| TC-14 | CA-7 error 400 tiene `codigo` y `mensaje` | 001-0000101 | 0 | 400 |
| TC-15 | CA-7 error 404 tiene `codigo` y `mensaje` | 001-9999999 | 100 | 404 |
| TC-16 | CA-7 error 422 tiene `codigo` y `mensaje` | 001-0000104 | 1.00 | 422 |

#### Ya cubiertas — `BusquedaApiTest` (3 casos)

| ID | Escenario | Resultado esperado |
|----|-----------|-------------------|
| TC-01 | Búsqueda legítima "Quispe" | 1 cuenta, HTTP 200 |
| TC-02 | Inyección SQL `zzz' OR '1'='1' --` | 0 cuentas (consulta parametrizada) |
| TC-03 | Apóstrofe legítimo "O'Brien" | 0 cuentas, sin error 500 |

#### Pendientes de implementar — `DepositosApiTest`

| ID | Escenario | HTTP esperado |
|----|-----------|---------------|
| TC-01 | Depósito válido suma al saldo | 200 |
| TC-02 | Falta campo monto | 400 |
| TC-03 | Monto nulo (campo `monto` explícito en null) | 400 |
| TC-04 | Monto negativo | 400 |
| TC-05 | Cuenta inexistente | 404 |
| TC-06 | Depósito no modifica otra cuenta | 200 |

**Archivo:** `src/test/java/pe/demo/ahorros/api/DepositosApiTest.java`

#### Pendientes de implementar — `InteresApiTest`

| ID | Escenario | HTTP esperado |
|----|-----------|---------------|
| TC-01 | Interés de cuenta AHO con saldo < 1000 (tasa 0) | 200, interes = 0 |
| TC-02 | Interés de cuenta AHO saldo 1000–10000 | 200, interes > 0 |
| TC-03 | Interés de cuenta AHP (tasa fija) | 200, interes > 0 |
| TC-04 | Interés de cuenta CTS | 200, interes > 0 |
| TC-05 | Cuenta inexistente | 404 |

**Archivo:** `src/test/java/pe/demo/ahorros/api/InteresApiTest.java`

#### Pendientes de implementar — `ReporteApiTest`

| ID | Escenario | HTTP esperado |
|----|-----------|---------------|
| TC-01 | `GET /api/cuentas/reportes/saldos-por-tipo` responde 200 con lista no vacía | 200 |
| TC-02 | Respuesta incluye los tipos AHO, AHP, CTS | 200 |

**Archivo:** `src/test/java/pe/demo/ahorros/api/ReporteApiTest.java`

---

### 2.5 `ReporteCuentasDao` — pruebas de repositorio con `@DataJpaTest`

**Tipo:** `@DataJpaTest` + `@AutoConfigureTestDatabase` (H2 automático).

| Escenario | Verificación |
|-----------|-------------|
| `buscarPorTitular` encuentra coincidencia parcial | Devuelve registros con LIKE |
| `buscarPorTitular` con cadena sin coincidencia | Lista vacía |
| `saldosPorTipo` agrupa correctamente | Resultado tiene los 3 tipos |

**Archivo:** `src/test/java/pe/demo/ahorros/repository/ReporteCuentasDaoTest.java`

---

## 3. Rutas y convenciones de nombrado

```
app/src/test/java/pe/demo/ahorros/
├── CuentasAhorroApiApplicationTests.java   ← Prueba de arranque del contexto
├── api/
│   ├── RetirosApiTest.java                 ← Pruebas HTTP de retiros (ya existe)
│   ├── BusquedaApiTest.java                ← Pruebas HTTP de búsqueda (ya existe)
│   ├── DepositosApiTest.java               ← Pruebas HTTP de depósitos (pendiente)
│   ├── InteresApiTest.java                 ← Pruebas HTTP de interés del mes (pendiente)
│   └── ReporteApiTest.java                 ← Pruebas HTTP de reportes (pendiente)
├── service/
│   └── CuentaServiceTest.java              ← Pruebas de lógica de negocio (pendiente)
├── exception/
│   └── GlobalExceptionHandlerTest.java     ← Pruebas del manejador de errores (pendiente)
├── legacy/
│   └── CalcIntLegTest.java                 ← Pruebas unitarias puras (pendiente)
└── repository/
    └── ReporteCuentasDaoTest.java          ← Pruebas de repositorio (pendiente)
```

**Reglas de nombrado:**

| Elemento | Convención | Ejemplo |
|----------|-----------|---------|
| Archivo de prueba | `<ClaseProbada>Test.java` | `CuentaServiceTest.java` |
| Paquete de prueba | Mismo que la clase probada | `pe.demo.ahorros.service` |
| Nombre del método | `tcNN_descripcion_resultadoEsperado()` | `tc03_cuentaInactiva_retorna422()` |
| Comentario de bloque | `// TC-NN  CA-X: descripción` | Ver `RetirosApiTest.java` |

---

## 4. Comandos para ejecutar las pruebas

Todos los comandos se ejecutan **desde la carpeta `app/`**:

```powershell
cd app
```

### Ejecutar todas las pruebas

```powershell
.\mvnw.cmd test
```

### Ejecutar una clase específica

```powershell
.\mvnw.cmd test -Dtest=RetirosApiTest
.\mvnw.cmd test -Dtest=BusquedaApiTest
.\mvnw.cmd test -Dtest=CalcIntLegTest
```

### Ejecutar un método específico

```powershell
.\mvnw.cmd test -Dtest=RetirosApiTest#tc01_retiroValido_descontaMontoMasItf
```

### Ejecutar con limpieza previa (recomendado en CI)

```powershell
.\mvnw.cmd clean test
```

### Ejecutar pruebas y generar reporte de cobertura JaCoCo

JaCoCo ya está configurado en `pom.xml` para generarse automáticamente en la fase `test`;
no hace falta un comando especial. El reporte queda en:

```
app/target/site/jacoco/index.html   ← Reporte HTML navegable
app/target/site/jacoco/jacoco.csv   ← Datos para integración CI
app/target/site/jacoco/jacoco.xml   ← Datos para herramientas (SonarQube, etc.)
```

Para abrir el reporte en el navegador (Windows):

```powershell
.\mvnw.cmd test
start target\site\jacoco\index.html
```

### Ejecutar solo las pruebas de un paquete

```powershell
.\mvnw.cmd test -Dtest="pe.demo.ahorros.api.*"
```

### Modo sin conexión a internet (red corporativa sin salida directa)

```powershell
.\mvnw.cmd -o test
```

---

## 5. Frameworks y bibliotecas recomendados

| Dependencia | Versión | Uso | Disponibilidad |
|-------------|---------|-----|----------------|
| **JUnit Jupiter** (`junit-jupiter`) | 5.x (vía Spring Boot 4.2) | Motor de pruebas | Incluida en `spring-boot-starter-webmvc-test` |
| **Mockito** (`mockito-core`, `mockito-junit-jupiter`) | 5.x (vía Spring Boot 4.2) | Mocks en pruebas de servicio | Incluida en `spring-boot-starter-webmvc-test` |
| **Spring MockMvc** | Spring Boot 4.2 | Pruebas de API HTTP | Incluida en `spring-boot-starter-webmvc-test` |
| **Hamcrest** | 2.x | Matchers en `andExpect(jsonPath(...))` | Incluida en Spring Boot |
| **H2 Database** | 2.x | Base de datos en memoria para pruebas | Incluida como `runtime` |
| **JaCoCo** (`jacoco-maven-plugin`) | 0.8.16 | Cobertura de código | Configurada en `pom.xml` |
| **AssertJ** | 3.x (vía Spring Boot) | Aserciones fluidas (alternativa a Hamcrest) | Incluida en Spring Boot |

> **Nota de importaciones:** este proyecto usa Spring Boot 4.x. La anotación `@AutoConfigureMockMvc`
> se importa desde `org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc`,
> **no** desde el paquete `org.springframework.boot.test.autoconfigure.web.servlet` que era el
> de Spring Boot 3.x. Ver la regla `.bob/rules/02-pruebas.md`.

### Anotaciones clave por tipo de prueba

```java
// Prueba unitaria pura (sin Spring)
@ExtendWith(MockitoExtension.class)
class CuentaServiceTest { ... }

// Prueba de API completa (levanta Spring Boot + H2)
@SpringBootTest
@AutoConfigureMockMvc  // org.springframework.boot.webmvc.test.autoconfigure
@Transactional         // si la prueba modifica datos
class RetirosApiTest { ... }

// Prueba de repositorio (solo capa JPA + H2)
@DataJpaTest
class ReporteCuentasDaoTest { ... }
```

---

## 6. Métricas de calidad y umbrales de cobertura

### Umbrales mínimos de JaCoCo (objetivo del equipo)

| Métrica | Umbral mínimo | Objetivo ideal |
|---------|--------------|----------------|
| **Instrucciones** | 70 % | 80 % |
| **Ramas (branches)** | 60 % | 75 % |
| **Métodos** | 80 % | 90 % |
| **Líneas** | 70 % | 80 % |

### Cobertura esperada por clase (con todas las pruebas)

| Clase | Cobertura esperada | Notas |
|-------|--------------------|-------|
| `CalcIntLeg` | > 95 % | Lógica pura; fácil de cubrir completamente |
| `CuentaService` | > 85 % | Todas las ramas de validación de retiro/depósito |
| `GlobalExceptionHandler` | > 90 % | Los 3 handlers se activan en las pruebas de API |
| `CuentaController` | > 80 % | Cubierto vía pruebas de API |
| `ReporteCuentasDao` | > 80 % | 2 métodos; cubierto con pruebas de repositorio |
| `NegocioException` / `SaldoInsuficienteException` | > 90 % | Constructores y getters |
| `Cuenta` / `Movimiento` | > 70 % | Getters/setters ejercidos por las pruebas de API |

### Criterios de calidad más allá de la cobertura

1. **Cada prueba verifica una sola cosa** (un método = un criterio de aceptación).
2. **Sin pruebas silenciosas:** toda prueba tiene al menos un `andExpect` o `assert` que puede fallar.
3. **Independencia:** `@Transactional` en clases que modifican datos; el orden de ejecución no importa.
4. **Casos borde documentados:** los comentarios de bloque (`// TC-NN  CA-X: ...`) indican el dato
   exacto y el resultado esperado, igual que en `RetirosApiTest`.
5. **La prueba es el contrato:** si una prueba falla, se corrige el código de producción, no la prueba.
   Una prueba solo se modifica cuando cambia la regla de negocio (decisión humana).
6. **Vulnerabilidades corregidas dejan prueba:** la prueba que demuestra el defecto se mantiene
   en el repositorio como regresión permanente (ver `BusquedaApiTest` para la inyección SQL).

### Referencia de cobertura observada

| Momento | Cobertura aprox. |
|---------|-----------------|
| Material base (solo `CuentasAhorroApiApplicationTests`) | 7 % |
| Con `RetirosApiTest` + `BusquedaApiTest` | ~50 % |
| Con todas las pruebas propuestas en esta estrategia | > 70 % (objetivo) |

---

## 7. Flujo de trabajo recomendado

```mermaid
flowchart LR
    A[Historia de usuario\ncriterios de aceptación] --> B[Tabla de casos\ncon casos borde]
    B --> C{Revisión humana\n¿cubre todo?}
    C -- No --> B
    C -- Sí --> D[Escribir pruebas\nJUnit API o unitaria]
    D --> E[Ejecutar pruebas\n.\mvnw.cmd test]
    E --> F{¿Hay fallos?}
    F -- Sí → defecto en código --> G[Corregir código\nde producción]
    G --> E
    F -- No --> H[Reporte JaCoCo\nstart target/site/jacoco/index.html]
    H --> I{¿Cobertura ≥ 70 %?}
    I -- No --> D
    I -- Sí --> J[/review + merge\na develop]
```

---

*Última actualización: 2026-12-16 — generado por Bob como parte del Lab 03 (Sesión 3).*
